package com.chamaaqui.api.model.usuario.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Refresh token usado para obter um novo par de tokens.")
public record RefreshTokenRequestDTO(
        @Schema(description = "Refresh token recebido no login ou no último refresh.",
                example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "O refresh token é obrigatório.")
        String refreshToken
) {
}
