package com.chamaaqui.api.model.moderacao.dto;

import java.util.UUID;

import com.chamaaqui.api.model.moderacao.enums.AcaoModeracaoEnum;

public record ModeracaoDTO(
        UUID administradorId,
        UUID alvoId,
        AcaoModeracaoEnum acao,
        String motivo
) {
}
