package com.chamaaqui.api.application.moderacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.chamaaqui.api.application.moderacao.mapper.ModeracaoMapper;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.avaliacao.AvaliacaoModel;
import com.chamaaqui.api.model.avaliacao.dto.ResumoAvaliacoesDTO;
import com.chamaaqui.api.model.moderacao.ModeracaoModel;
import com.chamaaqui.api.model.moderacao.dto.ListagemModeracoesDTO;
import com.chamaaqui.api.model.moderacao.dto.ModeracaoDTO;
import com.chamaaqui.api.model.moderacao.dto.ModeracaoResponseDTO;
import com.chamaaqui.api.model.moderacao.enums.AcaoModeracaoEnum;
import com.chamaaqui.api.model.moderacao.enums.AlvoModeracaoEnum;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.service.avaliacao.AvaliacaoService;
import com.chamaaqui.api.service.moderacao.ModeracaoService;
import com.chamaaqui.api.service.prestador.PrestadorService;
import com.chamaaqui.api.service.usuario.UsuarioService;

class ModeracaoUseCasesTest {

    private final ModeracaoMapper moderacaoMapper = new ModeracaoMapper();

    private ModeracaoService moderacaoService;
    private AvaliacaoService avaliacaoService;
    private PrestadorService prestadorService;
    private UsuarioService usuarioService;
    private UsuarioModel administrador;
    private PrestadorModel prestador;

    @BeforeEach
    void setUp() {
        moderacaoService = mock(ModeracaoService.class);
        avaliacaoService = mock(AvaliacaoService.class);
        prestadorService = mock(PrestadorService.class);
        usuarioService = mock(UsuarioService.class);

        administrador = new UsuarioModel();
        administrador.setId(UUID.randomUUID());
        administrador.setNome("Administrador");
        when(usuarioService.buscarReferencia(administrador.getId())).thenReturn(administrador);
        when(moderacaoService.indicaRemocao(AcaoModeracaoEnum.REMOVER)).thenReturn(true);
        when(moderacaoService.indicaRemocao(AcaoModeracaoEnum.RESTAURAR)).thenReturn(false);

        prestador = new PrestadorModel();
        prestador.setId(UUID.randomUUID());
    }

    @Test
    void removerAvaliacaoDeveRecalcularNotaERegistrarHistorico() {
        AvaliacaoModel avaliacao = new AvaliacaoModel();
        avaliacao.setId(UUID.randomUUID());
        avaliacao.setPrestador(prestador);
        ResumoAvaliacoesDTO resumo = new ResumoAvaliacoesDTO(4.0, 3L);
        when(avaliacaoService.buscarPorId(avaliacao.getId())).thenReturn(avaliacao);
        when(prestadorService.buscarComTravaParaAtualizarNota(prestador.getId())).thenReturn(prestador);
        when(avaliacaoService.calcularResumo(prestador.getId())).thenReturn(resumo);

        moderarAvaliacao().execute(new ModeracaoDTO(administrador.getId(), avaliacao.getId(),
                AcaoModeracaoEnum.REMOVER, "Ofensivo"));

        InOrder ordem = inOrder(prestadorService, avaliacaoService);
        ordem.verify(prestadorService).buscarComTravaParaAtualizarNota(prestador.getId());
        ordem.verify(avaliacaoService).alterarRemocao(avaliacao, true);
        ordem.verify(avaliacaoService).calcularResumo(prestador.getId());
        ordem.verify(prestadorService).atualizarNota(prestador, resumo);
        ModeracaoModel registro = registroSalvo();
        assertThat(registro.getAlvo()).isEqualTo(AlvoModeracaoEnum.AVALIACAO);
        assertThat(registro.getAlvoId()).isEqualTo(avaliacao.getId());
        assertThat(registro.getAcao()).isEqualTo(AcaoModeracaoEnum.REMOVER);
        assertThat(registro.getMotivo()).isEqualTo("Ofensivo");
        assertThat(registro.getUsuario()).isSameAs(administrador);
    }

    @Test
    void naoDeveRegistrarHistoricoQuandoARegraDaAvaliacaoFalhar() {
        AvaliacaoModel avaliacao = new AvaliacaoModel();
        avaliacao.setId(UUID.randomUUID());
        avaliacao.setPrestador(prestador);
        when(avaliacaoService.buscarPorId(avaliacao.getId())).thenReturn(avaliacao);
        when(avaliacaoService.alterarRemocao(avaliacao, false))
                .thenThrow(new ValidacaoException("A avaliação não está removida."));

        assertThatThrownBy(() -> moderarAvaliacao().execute(new ModeracaoDTO(administrador.getId(),
                avaliacao.getId(), AcaoModeracaoEnum.RESTAURAR, null)))
                .isInstanceOf(ValidacaoException.class);
        verify(moderacaoService, never()).registrar(any());
    }

    @Test
    void removerPrestadorDeveAlterarPerfilERegistrarHistorico() {
        when(prestadorService.buscarPorId(prestador.getId())).thenReturn(prestador);

        new ModerarPrestadorUseCase(moderacaoService, prestadorService, usuarioService, moderacaoMapper)
                .execute(new ModeracaoDTO(administrador.getId(), prestador.getId(), AcaoModeracaoEnum.RESTAURAR, null));

        verify(prestadorService).alterarRemocao(prestador, false);
        ModeracaoModel registro = registroSalvo();
        assertThat(registro.getAlvo()).isEqualTo(AlvoModeracaoEnum.PRESTADOR);
        assertThat(registro.getAlvoId()).isEqualTo(prestador.getId());
        assertThat(registro.getAcao()).isEqualTo(AcaoModeracaoEnum.RESTAURAR);
        assertThat(registro.getMotivo()).isNull();
    }

    @Test
    void listarDeveConverterOHistorico() {
        ModeracaoModel moderacao = new ModeracaoModel();
        moderacao.setUsuario(administrador);
        moderacao.setAlvo(AlvoModeracaoEnum.USUARIO);
        moderacao.setAcao(AcaoModeracaoEnum.SUSPENDER);
        moderacao.setCreatedAt(LocalDateTime.now());
        PageRequest pagina = PageRequest.of(0, 20);
        when(moderacaoService.listar(AlvoModeracaoEnum.USUARIO, pagina))
                .thenReturn(new PageImpl<>(List.of(moderacao), pagina, 1));

        Page<ModeracaoResponseDTO> resposta = new ListarModeracoesUseCase(moderacaoService, moderacaoMapper)
                .execute(new ListagemModeracoesDTO(AlvoModeracaoEnum.USUARIO, pagina));

        assertThat(resposta.getContent()).extracting(ModeracaoResponseDTO::administradorNome)
                .containsExactly("Administrador");
    }

    private ModerarAvaliacaoUseCase moderarAvaliacao() {
        return new ModerarAvaliacaoUseCase(moderacaoService, avaliacaoService, prestadorService, usuarioService,
                moderacaoMapper);
    }

    private ModeracaoModel registroSalvo() {
        ArgumentCaptor<ModeracaoModel> captor = ArgumentCaptor.forClass(ModeracaoModel.class);
        verify(moderacaoService).registrar(captor.capture());
        return captor.getValue();
    }
}
