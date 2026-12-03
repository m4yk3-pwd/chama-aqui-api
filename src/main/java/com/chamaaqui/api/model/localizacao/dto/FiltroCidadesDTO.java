package com.chamaaqui.api.model.localizacao.dto;

import org.springframework.data.domain.Pageable;

public record FiltroCidadesDTO(
        String siglaEstado,
        String nome,
        Pageable pageable
) {
}
