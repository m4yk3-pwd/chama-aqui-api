package com.chamaaqui.api.model.usuario.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Par de tokens JWT de acesso.")
public record TokenResponseDTO(
        @Schema(description = "Access token. Enviar no header Authorization: Bearer <token>.",
                example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        String accessToken,

        @Schema(description = "Refresh token. Usar em POST /auth/refresh para obter um novo par de tokens.",
                example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        String refreshToken,

        @Schema(description = "Tipo do token.", example = "Bearer")
        String tipo,

        @Schema(description = "Tempo de validade do access token, em segundos.", example = "900")
        long expiraEmSegundos
) {
}
