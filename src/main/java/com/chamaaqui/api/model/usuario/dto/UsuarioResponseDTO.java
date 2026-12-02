package com.chamaaqui.api.model.usuario.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados da conta de um usuário.")
public record UsuarioResponseDTO(
        @Schema(description = "Identificador do usuário.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,

        @Schema(description = "Nome do usuário.", example = "Maria da Silva")
        String nome,

        @Schema(description = "E-mail de login.", example = "maria@email.com")
        String email,

        @Schema(description = "Telefone de contato.", example = "31999999999")
        String telefone,

        @Schema(description = "URL pública da foto do usuário, quando enviada.",
                example = "https://imagens.chamaaqui.com.br/usuarios/3fa85f64-5717-4562-b3fc-2c963f66afa6.jpg")
        String fotoUrl,

        @Schema(description = "Situação da conta.", example = "ATIVA")
        StatusContaEnum status,

        @Schema(description = "Data de criação da conta.", example = "2026-11-30T14:00:00")
        LocalDateTime criadoEm
) {
}
