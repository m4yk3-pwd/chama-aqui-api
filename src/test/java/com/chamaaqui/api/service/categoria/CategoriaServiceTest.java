package com.chamaaqui.api.service.categoria;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.RecursoJaExistenteException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.repository.categoria.CategoriaRepository;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    @Test
    void deveGerarSlugSemAcentosEspacosOuSimbolos() {
        assertThat(categoriaService.gerarSlug("  Casa e Manutenção  ")).isEqualTo("casa-e-manutencao");
        assertThat(categoriaService.gerarSlug("Beleza & Bem-estar!")).isEqualTo("beleza-bem-estar");
        assertThat(categoriaService.gerarSlug("Aulas / Educação 2.0")).isEqualTo("aulas-educacao-2-0");
    }

    @Test
    void deveRejeitarNomeSemLetrasOuNumeros() {
        assertThatThrownBy(() -> categoriaService.gerarSlug("!!!"))
                .isInstanceOf(ValidacaoException.class);
    }

    @Test
    void deveAceitarNomeDisponivelNoCadastro() {
        when(categoriaRepository.existsByNomeIgnoreCase("Jardinagem")).thenReturn(false);
        when(categoriaRepository.existsBySlug("jardinagem")).thenReturn(false);

        categoriaService.validarNomeDisponivel(" Jardinagem ", null);

        verify(categoriaRepository).existsByNomeIgnoreCase("Jardinagem");
    }

    @Test
    void deveRejeitarNomeJaUsadoNoCadastro() {
        when(categoriaRepository.existsByNomeIgnoreCase("Limpeza")).thenReturn(true);

        assertThatThrownBy(() -> categoriaService.validarNomeDisponivel("Limpeza", null))
                .isInstanceOf(RecursoJaExistenteException.class);
    }

    @Test
    void deveRejeitarNomeComSlugJaUsadoNoCadastro() {
        when(categoriaRepository.existsByNomeIgnoreCase("Limpêza")).thenReturn(false);
        when(categoriaRepository.existsBySlug("limpeza")).thenReturn(true);

        assertThatThrownBy(() -> categoriaService.validarNomeDisponivel("Limpêza", null))
                .isInstanceOf(RecursoJaExistenteException.class);
    }

    @Test
    void deveIgnorarAPropriaCategoriaNaEdicao() {
        UUID id = UUID.randomUUID();
        when(categoriaRepository.existsByNomeIgnoreCaseAndIdNot("Limpeza", id)).thenReturn(false);
        when(categoriaRepository.existsBySlugAndIdNot("limpeza", id)).thenReturn(false);

        categoriaService.validarNomeDisponivel("Limpeza", id);

        verify(categoriaRepository, never()).existsByNomeIgnoreCase(any());
    }

    @Test
    void deveRejeitarNomeDeOutraCategoriaNaEdicao() {
        UUID id = UUID.randomUUID();
        when(categoriaRepository.existsByNomeIgnoreCaseAndIdNot("Limpeza", id)).thenReturn(true);

        assertThatThrownBy(() -> categoriaService.validarNomeDisponivel("Limpeza", id))
                .isInstanceOf(RecursoJaExistenteException.class);
    }

    @Test
    void deveSalvarCategoriaGerandoSlugAPartirDoNome() {
        CategoriaModel categoria = new CategoriaModel();
        categoria.setNome("Aulas e Educação");
        when(categoriaRepository.save(any(CategoriaModel.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        CategoriaModel salva = categoriaService.salvar(categoria);

        assertThat(salva.getSlug()).isEqualTo("aulas-e-educacao");
        assertThat(salva.getAtiva()).isTrue();
    }

    @Test
    void deveAlterarStatus() {
        CategoriaModel categoria = new CategoriaModel();
        when(categoriaRepository.save(categoria)).thenReturn(categoria);

        assertThat(categoriaService.alterarStatus(categoria, false).getAtiva()).isFalse();
    }

    @Test
    void deveBuscarCategoriasAtivasPorIds() {
        CategoriaModel casa = categoriaComStatus(true);
        CategoriaModel limpeza = categoriaComStatus(true);
        Set<UUID> ids = Set.of(casa.getId(), limpeza.getId());
        when(categoriaRepository.findAllById(ids)).thenReturn(List.of(casa, limpeza));

        assertThat(categoriaService.buscarAtivasPorIds(ids)).containsExactlyInAnyOrder(casa, limpeza);
    }

    @Test
    void deveRejeitarCategoriaInexistenteOuInativa() {
        CategoriaModel ativa = categoriaComStatus(true);
        CategoriaModel inativa = categoriaComStatus(false);
        Set<UUID> comInexistente = Set.of(ativa.getId(), UUID.randomUUID());
        Set<UUID> comInativa = Set.of(ativa.getId(), inativa.getId());
        when(categoriaRepository.findAllById(comInexistente)).thenReturn(List.of(ativa));
        when(categoriaRepository.findAllById(comInativa)).thenReturn(List.of(ativa, inativa));

        assertThatThrownBy(() -> categoriaService.buscarAtivasPorIds(comInexistente))
                .isInstanceOf(ValidacaoException.class);
        assertThatThrownBy(() -> categoriaService.buscarAtivasPorIds(comInativa))
                .isInstanceOf(ValidacaoException.class);
    }

    private CategoriaModel categoriaComStatus(boolean ativa) {
        CategoriaModel categoria = new CategoriaModel();
        categoria.setId(UUID.randomUUID());
        categoria.setAtiva(ativa);
        return categoria;
    }

    @Test
    void deveLancarExcecaoQuandoCategoriaNaoExistir() {
        UUID id = UUID.randomUUID();
        when(categoriaRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoriaService.buscarPorId(id))
                .isInstanceOf(EntidadeNaoEncontradaException.class);
    }
}
