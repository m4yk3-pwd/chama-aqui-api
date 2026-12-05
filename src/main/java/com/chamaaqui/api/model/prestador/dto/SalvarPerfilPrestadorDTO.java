package com.chamaaqui.api.model.prestador.dto;

import java.util.UUID;

public record SalvarPerfilPrestadorDTO(
        UUID usuarioId,
        PerfilPrestadorRequestDTO dados
) {
}
