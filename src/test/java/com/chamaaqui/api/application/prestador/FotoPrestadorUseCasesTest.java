package com.chamaaqui.api.application.prestador;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.mock.web.MockMultipartFile;

import com.chamaaqui.api.application.fotoprestador.mapper.FotoPrestadorMapper;
import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.fotoprestador.FotoPrestadorModel;
import com.chamaaqui.api.model.fotoprestador.dto.EnvioFotoPrestadorDTO;
import com.chamaaqui.api.model.fotoprestador.dto.FotoPrestadorResponseDTO;
import com.chamaaqui.api.model.fotoprestador.dto.RemocaoFotoPrestadorDTO;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.service.armazenamento.ArmazenamentoImagemService;
import com.chamaaqui.api.service.fotoprestador.FotoPrestadorService;
import com.chamaaqui.api.service.prestador.PrestadorService;

class FotoPrestadorUseCasesTest {

    private static final String URL = "https://imagens.chamaaqui.com.br/prestadores/foto.jpg";

    private final UUID usuarioId = UUID.randomUUID();
    private final MockMultipartFile arquivo = new MockMultipartFile("arquivo", new byte[]{1});

    private PrestadorService prestadorService;
    private FotoPrestadorService fotoPrestadorService;
    private ArmazenamentoImagemService armazenamentoImagemService;
    private PrestadorModel prestador;

    @BeforeEach
    void setUp() {
        prestadorService = mock(PrestadorService.class);
        fotoPrestadorService = mock(FotoPrestadorService.class);
        armazenamentoImagemService = mock(ArmazenamentoImagemService.class);
        prestador = new PrestadorModel();
        when(prestadorService.buscarDoUsuario(usuarioId)).thenReturn(prestador);
    }

    @Test
    void adicionarDeveValidarEnviarEGravarFoto() {
        FotoPrestadorModel foto = foto();
        when(armazenamentoImagemService.enviar(arquivo, ArmazenamentoImagemService.PASTA_PRESTADORES)).thenReturn(URL);
        when(fotoPrestadorService.adicionar(eq(prestador), any(FotoPrestadorModel.class))).thenReturn(foto);

        FotoPrestadorResponseDTO resposta = adicionarUseCase().execute(new EnvioFotoPrestadorDTO(usuarioId, arquivo, "Quadro"));

        assertThat(resposta.id()).isEqualTo(foto.getId());
        InOrder ordem = inOrder(fotoPrestadorService, armazenamentoImagemService);
        ordem.verify(fotoPrestadorService).validarNovaFoto(prestador, "Quadro");
        ordem.verify(armazenamentoImagemService).enviar(arquivo, ArmazenamentoImagemService.PASTA_PRESTADORES);
        ordem.verify(fotoPrestadorService).adicionar(eq(prestador), argThat(nova -> URL.equals(nova.getUrl())
                && "Quadro".equals(nova.getTextoAlternativo()) && nova.getPrestador() == prestador));
    }

    @Test
    void adicionarNaoDeveEnviarArquivoQuandoLimiteForAtingido() {
        doThrow(new ValidacaoException("O perfil pode ter no máximo 10 fotos."))
                .when(fotoPrestadorService).validarNovaFoto(prestador, null);

        assertThatThrownBy(() -> adicionarUseCase().execute(new EnvioFotoPrestadorDTO(usuarioId, arquivo, null)))
                .isInstanceOf(ValidacaoException.class);

        verify(armazenamentoImagemService, never()).enviar(any(), any());
    }

    @Test
    void adicionarDeveExigirPerfilCriado() {
        when(prestadorService.buscarDoUsuario(usuarioId))
                .thenThrow(new EntidadeNaoEncontradaException("Perfil de prestador não encontrado."));

        assertThatThrownBy(() -> adicionarUseCase().execute(new EnvioFotoPrestadorDTO(usuarioId, arquivo, null)))
                .isInstanceOf(EntidadeNaoEncontradaException.class);

        verify(armazenamentoImagemService, never()).enviar(any(), any());
    }

    @Test
    void removerDeveTirarDaGaleriaEApagarArquivo() {
        FotoPrestadorModel foto = foto();
        when(fotoPrestadorService.buscarDoPrestador(prestador, foto.getId())).thenReturn(foto);

        removerUseCase().execute(new RemocaoFotoPrestadorDTO(usuarioId, foto.getId()));

        InOrder ordem = inOrder(fotoPrestadorService, armazenamentoImagemService);
        ordem.verify(fotoPrestadorService).remover(prestador, foto);
        ordem.verify(armazenamentoImagemService).remover(URL);
    }

    @Test
    void removerNaoDeveApagarArquivoQuandoFotoNaoForDoPrestador() {
        UUID fotoId = UUID.randomUUID();
        when(fotoPrestadorService.buscarDoPrestador(prestador, fotoId))
                .thenThrow(new EntidadeNaoEncontradaException("Foto não encontrada."));

        assertThatThrownBy(() -> removerUseCase().execute(new RemocaoFotoPrestadorDTO(usuarioId, fotoId)))
                .isInstanceOf(EntidadeNaoEncontradaException.class);

        verify(armazenamentoImagemService, never()).remover(any());
    }

    private AdicionarFotoPrestadorUseCase adicionarUseCase() {
        return new AdicionarFotoPrestadorUseCase(prestadorService, fotoPrestadorService, armazenamentoImagemService,
                new FotoPrestadorMapper());
    }

    private RemoverFotoPrestadorUseCase removerUseCase() {
        return new RemoverFotoPrestadorUseCase(prestadorService, fotoPrestadorService, armazenamentoImagemService);
    }

    private FotoPrestadorModel foto() {
        FotoPrestadorModel foto = new FotoPrestadorModel();
        foto.setId(UUID.randomUUID());
        foto.setUrl(URL);
        return foto;
    }
}
