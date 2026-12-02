package com.chamaaqui.api.model.usuario.dto;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Usuário criado no cadastro.")
public record UsuarioCadastradoResponseDTO(
        @Schema(description = "Identificador do usuário.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,

        @Schema(description = "Nome do usuário.", example = "Maria da Silva")
        String nome,

        @Schema(description = "E-mail do usuário, normalizado em minúsculas.", example = "maria@email.com")
        String email,

        @Schema(description = "Código do perfil atribuído.", example = "CLIENTE")
        String perfil
) {
}
