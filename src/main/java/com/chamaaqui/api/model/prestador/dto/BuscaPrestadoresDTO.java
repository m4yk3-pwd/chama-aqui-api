package com.chamaaqui.api.model.prestador.dto;

import org.springframework.data.domain.Pageable;

public record BuscaPrestadoresDTO(
        FiltroBuscaPrestadorDTO filtro,
        Pageable pageable
) {
}
