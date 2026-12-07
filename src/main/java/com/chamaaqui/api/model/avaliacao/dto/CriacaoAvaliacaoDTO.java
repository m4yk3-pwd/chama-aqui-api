package com.chamaaqui.api.model.avaliacao.dto;

import java.util.UUID;

public record CriacaoAvaliacaoDTO(
        UUID clienteId,
        AvaliacaoRequestDTO dados
) {
}
