package com.chamaaqui.api.model.contatoprestador.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Forma de contato do prestador.")
public record ContatoPrestadorResponseDTO(
        @Schema(description = "Código do tipo de contato.", example = "WHATSAPP")
        String tipo,

        @Schema(description = "Nome do tipo de contato.", example = "WhatsApp")
        String tipoNome,

        @Schema(description = "Valor normalizado do contato. Telefone e WhatsApp: só dígitos, com DDD.",
                example = "31999999999")
        String valor,

        @Schema(description = "Indica o contato principal.", example = "true")
        Boolean principal,

        @Schema(description = "Link de contato direto (RF13), quando aplicável.", example = "https://wa.me/5531999999999")
        String link
) {
}
