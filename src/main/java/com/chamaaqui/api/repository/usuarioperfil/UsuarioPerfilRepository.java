package com.chamaaqui.api.repository.usuarioperfil;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.chamaaqui.api.model.usuarioperfil.UsuarioPerfilId;
import com.chamaaqui.api.model.usuarioperfil.UsuarioPerfilModel;

public interface UsuarioPerfilRepository extends JpaRepository<UsuarioPerfilModel, UsuarioPerfilId> {

    @Query("""
            SELECT DISTINCT up FROM UsuarioPerfilModel up
            JOIN FETCH up.perfil p
            LEFT JOIN FETCH p.acoes
            WHERE up.id.usuarioId = :usuarioId
            """)
    List<UsuarioPerfilModel> buscarComPerfilEAcoesPorUsuario(@Param("usuarioId") UUID usuarioId);
}
