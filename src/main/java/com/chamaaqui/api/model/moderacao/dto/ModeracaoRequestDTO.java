package com.chamaaqui.api.model.moderacao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados opcionais da ação de moderação.")
public record ModeracaoRequestDTO(
        @Schema(description = "Motivo da ação, guardado no histórico de moderação.",
                example = "Comentário com conteúdo ofensivo.", maxLength = 500)
        @Size(max = 500, message = "O motivo deve ter no máximo 500 caracteres.")
        String motivo
) {
}
