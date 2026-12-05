package com.chamaaqui.api.model.solicitacao.dto;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Pedido de serviço do cliente para um prestador.")
public record SolicitacaoRequestDTO(
        @Schema(description = "Id do perfil do prestador (ver GET /prestadores).",
                example = "3fa85f64-5717-4562-b3fc-2c963f66afa6", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "O prestador é obrigatório.")
        UUID prestadorId,

        @Schema(description = "Id de um serviço do prestador, quando o pedido for sobre um serviço específico.",
                example = "0b9a4a6e-0a8f-4d0f-9c5a-1d2e3f4a5b6c")
        UUID servicoId,

        @Schema(description = "O que o cliente precisa.", example = "Preciso trocar a resistência do chuveiro.",
                requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 2000)
        @NotBlank(message = "A descrição é obrigatória.")
        @Size(max = 2000, message = "A descrição deve ter no máximo 2000 caracteres.")
        String descricao
) {
}
