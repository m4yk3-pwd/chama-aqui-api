package com.chamaaqui.api.model.categoria.dto;

import java.util.UUID;

public record AlteracaoStatusCategoriaDTO(
        UUID id,
        boolean ativa
) {
}
