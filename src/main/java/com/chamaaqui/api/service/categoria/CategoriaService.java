package com.chamaaqui.api.service.categoria;

import java.text.Normalizer;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.RecursoJaExistenteException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.repository.categoria.CategoriaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public Page<CategoriaModel> listarAtivas(Pageable pageable) {
        return categoriaRepository.findAllByAtivaTrue(pageable);
    }

    public Page<CategoriaModel> listarTodas(Pageable pageable) {
        return categoriaRepository.findAll(pageable);
    }

    public CategoriaModel buscarPorId(UUID id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException(
                        String.format("Categoria com id %s não encontrada.", id)));
    }

    public Set<CategoriaModel> buscarAtivasPorIds(Set<UUID> ids) {
        List<CategoriaModel> categorias = categoriaRepository.findAllById(ids);
        boolean todasAtivas = categorias.stream().allMatch(categoria -> Boolean.TRUE.equals(categoria.getAtiva()));

        if (categorias.size() != ids.size() || !todasAtivas) {
            throw new ValidacaoException("Categoria inexistente ou inativa: escolha entre as categorias ativas.");
        }
        return new HashSet<>(categorias);
    }

    public void validarNomeDisponivel(String nome, UUID idIgnorado) {
        String nomeNormalizado = nome.trim();
        String slug = gerarSlug(nomeNormalizado);

        boolean nomeEmUso = idIgnorado == null
                ? categoriaRepository.existsByNomeIgnoreCase(nomeNormalizado)
                : categoriaRepository.existsByNomeIgnoreCaseAndIdNot(nomeNormalizado, idIgnorado);
        boolean slugEmUso = idIgnorado == null
                ? categoriaRepository.existsBySlug(slug)
                : categoriaRepository.existsBySlugAndIdNot(slug, idIgnorado);

        if (nomeEmUso || slugEmUso) {
            throw new RecursoJaExistenteException("Já existe uma categoria com este nome.");
        }
    }

    public CategoriaModel salvar(CategoriaModel categoria) {
        categoria.setSlug(gerarSlug(categoria.getNome()));
        return categoriaRepository.save(categoria);
    }

    public CategoriaModel alterarStatus(CategoriaModel categoria, boolean ativa) {
        categoria.setAtiva(ativa);
        return categoriaRepository.save(categoria);
    }

    public String gerarSlug(String nome) {
        String slug = Normalizer.normalize(nome, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-+|-+$)", "");

        if (slug.isEmpty()) {
            throw new ValidacaoException("O nome da categoria deve conter letras ou números.");
        }
        return slug;
    }
}
