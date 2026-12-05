package com.chamaaqui.api.model.moderacao.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.chamaaqui.api.model.moderacao.enums.AcaoModeracaoEnum;
import com.chamaaqui.api.model.moderacao.enums.AlvoModeracaoEnum;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Registro do histórico de moderação.")
public record ModeracaoResponseDTO(
        @Schema(description = "Id do registro.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,

        @Schema(description = "Id do administrador que executou a ação.", example = "7c9e6679-7425-40de-944b-e07fc1f90ae7")
        UUID administradorId,

        @Schema(description = "Nome do administrador que executou a ação.", example = "Administrador")
        String administradorNome,

        @Schema(description = "Tipo do alvo da ação.", example = "AVALIACAO")
        AlvoModeracaoEnum alvo,

        @Schema(description = "Id do alvo da ação (avaliação, perfil de prestador ou usuário).",
                example = "9b2f6c1e-1d2a-4f3b-8c4d-5e6f7a8b9c0d")
        UUID alvoId,

        @Schema(description = "Ação executada.", example = "REMOVER")
        AcaoModeracaoEnum acao,

        @Schema(description = "Motivo informado, quando houver.", example = "Comentário com conteúdo ofensivo.")
        String motivo,

        @Schema(description = "Data e hora da ação.", example = "2026-12-02T10:30:00")
        LocalDateTime createdAt
) {
}
