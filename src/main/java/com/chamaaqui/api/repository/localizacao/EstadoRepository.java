package com.chamaaqui.api.repository.localizacao;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chamaaqui.api.model.localizacao.EstadoModel;

public interface EstadoRepository extends JpaRepository<EstadoModel, UUID> {

    Optional<EstadoModel> findBySigla(String sigla);
}
