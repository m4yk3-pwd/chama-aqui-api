package com.chamaaqui.api.repository.usuario;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chamaaqui.api.model.usuario.UsuarioModel;

public interface UsuarioRepository extends JpaRepository<UsuarioModel, UUID>, UsuarioBuscaRepository {

    Optional<UsuarioModel> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, UUID id);
}
