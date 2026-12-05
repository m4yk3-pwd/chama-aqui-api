package com.chamaaqui.api.model.solicitacao.dto;

import java.util.UUID;

public record AcaoSolicitacaoDTO(
        UUID solicitacaoId,
        UUID usuarioId
) {
}
