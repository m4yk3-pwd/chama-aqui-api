package com.chamaaqui.api.application.favorito;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.chamaaqui.api.application.disponibilidade.mapper.DisponibilidadeMapper;
import com.chamaaqui.api.application.categoria.mapper.CategoriaMapper;
import com.chamaaqui.api.application.contatoprestador.mapper.ContatoPrestadorMapper;
import com.chamaaqui.api.application.favorito.mapper.FavoritoMapper;
import com.chamaaqui.api.application.fotoprestador.mapper.FotoPrestadorMapper;
import com.chamaaqui.api.application.localizacao.mapper.LocalizacaoMapper;
import com.chamaaqui.api.application.prestador.mapper.PrestadorMapper;
import com.chamaaqui.api.application.servico.mapper.ServicoMapper;
import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.model.favorito.FavoritoModel;
import com.chamaaqui.api.model.favorito.dto.FavoritoDTO;
import com.chamaaqui.api.model.favorito.dto.FavoritoResponseDTO;
import com.chamaaqui.api.model.favorito.dto.ListagemFavoritosDTO;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.service.favorito.FavoritoService;
import com.chamaaqui.api.service.prestador.PrestadorService;
import com.chamaaqui.api.service.usuario.UsuarioService;

class FavoritoUseCasesTest {

    private final FavoritoMapper favoritoMapper = new FavoritoMapper(new PrestadorMapper(new LocalizacaoMapper(),
            new CategoriaMapper(), new ContatoPrestadorMapper(), new ServicoMapper(), new FotoPrestadorMapper(), new DisponibilidadeMapper()));

    private PrestadorService prestadorService;
    private UsuarioService usuarioService;
    private FavoritoService favoritoService;
    private UsuarioModel cliente;
    private PrestadorModel prestador;

    @BeforeEach
    void setUp() {
        prestadorService = mock(PrestadorService.class);
        usuarioService = mock(UsuarioService.class);
        favoritoService = mock(FavoritoService.class);

        cliente = new UsuarioModel();
        cliente.setId(UUID.randomUUID());
        prestador = new PrestadorModel();
        prestador.setId(UUID.randomUUID());
        prestador.setUsuario(new UsuarioModel());
        prestador.setNomeProfissional("João Eletricista");
    }

    @Test
    void adicionarDeveExigirPrestadorVisivelEGravarFavoritoDoCliente() {
        when(prestadorService.buscarPublico(prestador.getId())).thenReturn(prestador);
        when(usuarioService.buscarReferencia(cliente.getId())).thenReturn(cliente);

        adicionarUseCase().execute(new FavoritoDTO(cliente.getId(), prestador.getId()));

        verify(favoritoService).adicionar(argThat(favorito -> favorito.getUsuario() == cliente
                && favorito.getPrestador() == prestador
                && favorito.getId().getUsuarioId().equals(cliente.getId())
                && favorito.getId().getPrestadorId().equals(prestador.getId())));
    }

    @Test
    void adicionarNaoDeveGravarQuandoPrestadorNaoEstiverVisivel() {
        when(prestadorService.buscarPublico(prestador.getId()))
                .thenThrow(new EntidadeNaoEncontradaException("Perfil de prestador não encontrado."));

        assertThatThrownBy(() -> adicionarUseCase().execute(new FavoritoDTO(cliente.getId(), prestador.getId())))
                .isInstanceOf(EntidadeNaoEncontradaException.class);

        verify(favoritoService, never()).adicionar(any());
    }

    @Test
    void removerDeveRepassarClienteEPrestador() {
        new RemoverFavoritoUseCase(favoritoService).execute(new FavoritoDTO(cliente.getId(), prestador.getId()));

        verify(favoritoService).remover(cliente.getId(), prestador.getId());
    }

    @Test
    void listarIdsDeveRepassarOClienteLogado() {
        when(favoritoService.listarIdsDosPrestadores(cliente.getId())).thenReturn(List.of(prestador.getId()));

        assertThat(new ListarIdsFavoritosUseCase(favoritoService).execute(cliente.getId()))
                .containsExactly(prestador.getId());
    }

    @Test
    void listarDeveConverterFavoritosEmResumoDoPrestador() {
        Pageable pageable = PageRequest.of(0, 20);
        FavoritoModel favorito = favoritoMapper.paraModel(cliente, prestador);
        when(favoritoService.listarDoUsuario(cliente.getId(), pageable))
                .thenReturn(new PageImpl<>(List.of(favorito), pageable, 1));

        Page<FavoritoResponseDTO> pagina = new ListarFavoritosUseCase(favoritoService, favoritoMapper)
                .execute(new ListagemFavoritosDTO(cliente.getId(), pageable));

        assertThat(pagina.getContent()).singleElement().satisfies(item -> {
            assertThat(item.prestador().id()).isEqualTo(prestador.getId());
            assertThat(item.prestador().nomeProfissional()).isEqualTo("João Eletricista");
        });
    }

    private AdicionarFavoritoUseCase adicionarUseCase() {
        return new AdicionarFavoritoUseCase(prestadorService, usuarioService, favoritoService, favoritoMapper);
    }
}
