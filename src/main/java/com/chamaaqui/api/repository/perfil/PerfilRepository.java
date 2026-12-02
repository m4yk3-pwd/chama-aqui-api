package com.chamaaqui.api.repository.perfil;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chamaaqui.api.model.perfil.PerfilModel;

public interface PerfilRepository extends JpaRepository<PerfilModel, UUID> {

    Optional<PerfilModel> findByCodigo(String codigo);
}
