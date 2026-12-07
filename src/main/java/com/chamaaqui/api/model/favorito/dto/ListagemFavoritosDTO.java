package com.chamaaqui.api.model.favorito.dto;

import java.util.UUID;

import org.springframework.data.domain.Pageable;

public record ListagemFavoritosDTO(
        UUID usuarioId,
        Pageable pageable
) {
}
