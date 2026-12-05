package com.chamaaqui.api.model.solicitacao.dto;

import java.util.UUID;

import org.springframework.data.domain.Pageable;

import com.chamaaqui.api.model.solicitacao.StatusSolicitacaoEnum;

public record ListagemSolicitacoesDTO(
        UUID usuarioId,
        StatusSolicitacaoEnum status,
        Pageable pageable
) {
}
