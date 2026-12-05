package com.chamaaqui.api.repository.categoria;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.chamaaqui.api.model.categoria.CategoriaModel;

public interface CategoriaRepository extends JpaRepository<CategoriaModel, UUID> {

    Page<CategoriaModel> findAllByAtivaTrue(Pageable pageable);

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, UUID id);

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, UUID id);
}
