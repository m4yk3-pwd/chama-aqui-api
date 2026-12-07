package com.chamaaqui.api.repository.avaliacao;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.chamaaqui.api.model.avaliacao.AvaliacaoModel;
import com.chamaaqui.api.model.avaliacao.dto.ResumoAvaliacoesDTO;

public interface AvaliacaoRepository extends JpaRepository<AvaliacaoModel, UUID> {

    boolean existsBySolicitacaoId(UUID solicitacaoId);

    @Query("SELECT a.solicitacao.id FROM AvaliacaoModel a WHERE a.solicitacao.id IN :solicitacaoIds")
    Set<UUID> buscarSolicitacoesAvaliadas(@Param("solicitacaoIds") Collection<UUID> solicitacaoIds);

    Page<AvaliacaoModel> findByPrestadorIdAndRemovidaFalse(UUID prestadorId, Pageable pageable);

    @Query("""
            SELECT new com.chamaaqui.api.model.avaliacao.dto.ResumoAvaliacoesDTO(avg(a.nota), count(a))
            FROM AvaliacaoModel a
            WHERE a.prestador.id = :prestadorId AND a.removida = false
            """)
    ResumoAvaliacoesDTO calcularResumo(@Param("prestadorId") UUID prestadorId);
}
