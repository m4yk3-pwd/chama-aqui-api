package com.chamaaqui.api.model.solicitacao.dto;

import java.util.UUID;

public record CriacaoSolicitacaoDTO(
        UUID clienteId,
        SolicitacaoRequestDTO dados
) {
}
