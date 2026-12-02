package com.chamaaqui.api.repository.usuarioacao;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.chamaaqui.api.model.usuarioacao.UsuarioAcaoId;
import com.chamaaqui.api.model.usuarioacao.UsuarioAcaoModel;

public interface UsuarioAcaoRepository extends JpaRepository<UsuarioAcaoModel, UsuarioAcaoId> {

    @Query("""
            SELECT ua FROM UsuarioAcaoModel ua
            JOIN FETCH ua.acao
            WHERE ua.id.usuarioId = :usuarioId
            """)
    List<UsuarioAcaoModel> buscarComAcaoPorUsuario(@Param("usuarioId") UUID usuarioId);
}
