package com.chamaaqui.api.repository.favorito;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.chamaaqui.api.model.favorito.FavoritoId;
import com.chamaaqui.api.model.favorito.FavoritoModel;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;

public interface FavoritoRepository extends JpaRepository<FavoritoModel, FavoritoId> {

    @Query("SELECT f.id.prestadorId FROM FavoritoModel f WHERE f.id.usuarioId = :usuarioId")
    List<UUID> buscarIdsDosPrestadoresDoUsuario(@Param("usuarioId") UUID usuarioId);

    @Query(value = """
            SELECT f FROM FavoritoModel f
            JOIN FETCH f.prestador p
            JOIN FETCH p.usuario u
            WHERE f.id.usuarioId = :usuarioId AND p.perfilRemovido = false AND u.status = :statusAtivo
            """,
            countQuery = """
            SELECT count(f) FROM FavoritoModel f
            JOIN f.prestador p
            JOIN p.usuario u
            WHERE f.id.usuarioId = :usuarioId AND p.perfilRemovido = false AND u.status = :statusAtivo
            """)
    Page<FavoritoModel> buscarVisiveisDoUsuario(@Param("usuarioId") UUID usuarioId,
                                                @Param("statusAtivo") StatusContaEnum statusAtivo,
                                                Pageable pageable);
}
