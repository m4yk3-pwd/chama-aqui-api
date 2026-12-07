package com.chamaaqui.api.model.avaliacao.dto;

import java.util.UUID;

import org.springframework.data.domain.Pageable;

public record ListagemAvaliacoesDTO(
        UUID prestadorId,
        Pageable pageable
) {
}
