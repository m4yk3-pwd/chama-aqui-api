package com.chamaaqui.api.model.categoria.dto;

import java.util.UUID;

public record AtualizacaoCategoriaDTO(
        UUID id,
        CategoriaRequestDTO dados
) {
}
