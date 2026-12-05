package com.chamaaqui.api.model.contatoprestador.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Forma de contato do prestador.")
public record ContatoPrestadorRequestDTO(
        @Schema(description = "Código do tipo de contato (ver GET /tipos-contato).", example = "WHATSAPP",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "O tipo de contato é obrigatório.")
        String tipo,

        @Schema(description = "Valor do contato. Telefone e WhatsApp: DDD + número, com ou sem máscara.",
                example = "(31) 99999-9999", requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255)
        @NotBlank(message = "O valor do contato é obrigatório.")
        @Size(max = 255, message = "O valor do contato deve ter no máximo 255 caracteres.")
        String valor,

        @Schema(description = "Indica o contato principal. Se nenhum for marcado, o primeiro da lista é o principal.",
                example = "true")
        Boolean principal
) {
}
