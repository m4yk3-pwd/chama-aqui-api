package com.chamaaqui.api.repository.solicitacao;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.chamaaqui.api.model.solicitacao.SolicitacaoModel;
import com.chamaaqui.api.model.solicitacao.StatusSolicitacaoEnum;

public interface SolicitacaoRepository extends JpaRepository<SolicitacaoModel, UUID> {

    Page<SolicitacaoModel> findByUsuarioId(UUID usuarioId, Pageable pageable);

    Page<SolicitacaoModel> findByUsuarioIdAndStatus(UUID usuarioId, StatusSolicitacaoEnum status, Pageable pageable);

    Page<SolicitacaoModel> findByPrestadorId(UUID prestadorId, Pageable pageable);

    Page<SolicitacaoModel> findByPrestadorIdAndStatus(UUID prestadorId, StatusSolicitacaoEnum status, Pageable pageable);
}
