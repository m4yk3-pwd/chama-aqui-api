package com.chamaaqui.api.model.favorito.dto;

import java.util.UUID;

public record FavoritoDTO(
        UUID usuarioId,
        UUID prestadorId
) {
}
