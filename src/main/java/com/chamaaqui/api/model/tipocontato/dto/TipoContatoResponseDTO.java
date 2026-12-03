package com.chamaaqui.api.model.tipocontato.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Tipo de contato disponível para o perfil do prestador.")
public record TipoContatoResponseDTO(
        @Schema(description = "Código usado no cadastro do contato.", example = "WHATSAPP")
        String codigo,

        @Schema(description = "Nome do tipo de contato.", example = "WhatsApp")
        String nome,

        @Schema(description = "Identificador do ícone exibido no front-end.", example = "whatsapp")
        String icone
) {
}
