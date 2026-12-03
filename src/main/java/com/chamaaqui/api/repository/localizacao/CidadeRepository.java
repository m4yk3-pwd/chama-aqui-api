package com.chamaaqui.api.repository.localizacao;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.chamaaqui.api.model.localizacao.CidadeModel;
import com.chamaaqui.api.model.localizacao.EstadoModel;

public interface CidadeRepository extends JpaRepository<CidadeModel, UUID> {

    Page<CidadeModel> findByEstado(EstadoModel estado, Pageable pageable);

    Page<CidadeModel> findByEstadoAndNomeContainingIgnoreCase(EstadoModel estado, String nome, Pageable pageable);
}
