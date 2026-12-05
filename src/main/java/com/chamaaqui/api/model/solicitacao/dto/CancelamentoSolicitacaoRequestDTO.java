package com.chamaaqui.api.model.solicitacao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados opcionais do cancelamento.")
public record CancelamentoSolicitacaoRequestDTO(
        @Schema(description = "Motivo do cancelamento.", example = "Consegui resolver sozinho.", maxLength = 500)
        @Size(max = 500, message = "O motivo deve ter no máximo 500 caracteres.")
        String motivo
) {
}
