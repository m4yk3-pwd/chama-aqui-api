package com.chamaaqui.api.model.solicitacao.dto;

import java.util.UUID;

public record CancelamentoSolicitacaoDTO(
        UUID solicitacaoId,
        UUID clienteId,
        String motivo
) {
}
