package com.chamaaqui.api.model.fotoprestador.dto;

import java.util.UUID;

public record RemocaoFotoPrestadorDTO(
        UUID usuarioId,
        UUID fotoId
) {
}
