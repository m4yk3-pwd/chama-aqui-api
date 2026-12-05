package com.chamaaqui.api.repository.fotoprestador;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chamaaqui.api.model.fotoprestador.FotoPrestadorModel;

public interface FotoPrestadorRepository extends JpaRepository<FotoPrestadorModel, UUID> {
}
