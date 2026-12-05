package com.chamaaqui.api.application.categoria;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.chamaaqui.api.application.categoria.mapper.CategoriaMapper;
import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.RecursoJaExistenteException;
import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.categoria.dto.AlteracaoStatusCategoriaDTO;
import com.chamaaqui.api.model.categoria.dto.AtualizacaoCategoriaDTO;
import com.chamaaqui.api.model.categoria.dto.CategoriaRequestDTO;
import com.chamaaqui.api.model.categoria.dto.CategoriaResponseDTO;
import com.chamaaqui.api.repository.categoria.CategoriaRepository;
import com.chamaaqui.api.service.categoria.CategoriaService;

class CategoriaUseCasesTest {

    private final Pageable pageable = PageRequest.of(0, 20);
    private final CategoriaMapper categoriaMapper = new CategoriaMapper();
    private final CategoriaRequestDTO dados = new CategoriaRequestDTO("Jardinagem", "Poda e paisagismo.", "planta");

    private CategoriaService categoriaService;
    private CategoriaModel categoria;

    @BeforeEach
    void setUp() {
        categoriaService = mock(CategoriaService.class);
        categoria = new CategoriaModel();
        categoria.setId(UUID.randomUUID());
        categoria.setNome("Jardinagem");
        categoria.setSlug("jardinagem");
    }

    @Test
    void listarAtivasDeveConverterPaginaParaDTO() {
        when(categoriaService.listarAtivas(pageable)).thenReturn(new PageImpl<>(List.of(categoria), pageable, 1));

        Page<CategoriaResponseDTO> pagina = new ListarCategoriasAtivasUseCase(categoriaService, categoriaMapper).execute(pageable);

        assertThat(pagina.getTotalElements()).isEqualTo(1);
        assertThat(pagina.getContent().getFirst().slug()).isEqualTo("jardinagem");
    }

    @Test
    void listarTodasDeveConverterPaginaParaDTO() {
        categoria.setAtiva(false);
        when(categoriaService.listarTodas(pageable)).thenReturn(new PageImpl<>(List.of(categoria), pageable, 1));

        Page<CategoriaResponseDTO> pagina = new ListarTodasCategoriasUseCase(categoriaService, categoriaMapper).execute(pageable);

        assertThat(pagina.getContent().getFirst().ativa()).isFalse();
    }

    @Test
    void buscarDeveRetornarCategoriaOuLancarNaoEncontrada() {
        CategoriaRepository categoriaRepository = mock(CategoriaRepository.class);
        UUID inexistente = UUID.randomUUID();
        when(categoriaRepository.findById(categoria.getId())).thenReturn(Optional.of(categoria));
        when(categoriaRepository.findById(inexistente)).thenReturn(Optional.empty());
        BuscarCategoriaUseCase buscarCategoriaUseCase = new BuscarCategoriaUseCase(categoriaRepository, categoriaMapper);

        assertThat(buscarCategoriaUseCase.execute(categoria.getId()).nome()).isEqualTo("Jardinagem");
        assertThatThrownBy(() -> buscarCategoriaUseCase.execute(inexistente))
                .isInstanceOf(EntidadeNaoEncontradaException.class)
                .hasMessageContaining("Categoria");
    }

    @Test
    void cadastrarDeveValidarNomeAntesDeSalvar() {
        when(categoriaService.salvar(any(CategoriaModel.class))).thenReturn(categoria);

        CategoriaResponseDTO resposta = new CadastrarCategoriaUseCase(categoriaService, categoriaMapper).execute(dados);

        assertThat(resposta.id()).isEqualTo(categoria.getId());
        InOrder ordem = inOrder(categoriaService);
        ordem.verify(categoriaService).validarNomeDisponivel("Jardinagem", null);
        ordem.verify(categoriaService).salvar(argThat(nova -> "Jardinagem".equals(nova.getNome())
                && "planta".equals(nova.getIcone())));
    }

    @Test
    void cadastrarNaoDeveSalvarQuandoNomeEstiverEmUso() {
        doThrow(new RecursoJaExistenteException("Já existe uma categoria com este nome."))
                .when(categoriaService).validarNomeDisponivel("Jardinagem", null);

        assertThatThrownBy(() -> new CadastrarCategoriaUseCase(categoriaService, categoriaMapper).execute(dados))
                .isInstanceOf(RecursoJaExistenteException.class);
        verify(categoriaService, never()).salvar(any());
    }

    @Test
    void atualizarDeveBuscarValidarIgnorandoOProprioIdESalvar() {
        when(categoriaService.buscarPorId(categoria.getId())).thenReturn(categoria);
        when(categoriaService.salvar(categoria)).thenReturn(categoria);

        CategoriaResponseDTO resposta = new AtualizarCategoriaUseCase(categoriaService, categoriaMapper)
                .execute(new AtualizacaoCategoriaDTO(categoria.getId(), dados));

        assertThat(resposta.id()).isEqualTo(categoria.getId());
        InOrder ordem = inOrder(categoriaService);
        ordem.verify(categoriaService).buscarPorId(categoria.getId());
        ordem.verify(categoriaService).validarNomeDisponivel("Jardinagem", categoria.getId());
        ordem.verify(categoriaService).salvar(categoria);
        assertThat(categoria.getDescricao()).isEqualTo("Poda e paisagismo.");
    }

    @Test
    void atualizarNaoDeveSalvarQuandoCategoriaNaoExistir() {
        UUID id = UUID.randomUUID();
        when(categoriaService.buscarPorId(id)).thenThrow(new EntidadeNaoEncontradaException("Categoria não encontrada."));

        assertThatThrownBy(() -> new AtualizarCategoriaUseCase(categoriaService, categoriaMapper)
                .execute(new AtualizacaoCategoriaDTO(id, dados)))
                .isInstanceOf(EntidadeNaoEncontradaException.class);
        verify(categoriaService, never()).salvar(any());
    }

    @Test
    void alterarStatusDeveBuscarEAplicarStatus() {
        when(categoriaService.buscarPorId(categoria.getId())).thenReturn(categoria);

        new AlterarStatusCategoriaUseCase(categoriaService)
                .execute(new AlteracaoStatusCategoriaDTO(categoria.getId(), false));

        verify(categoriaService).alterarStatus(categoria, false);
    }
}
