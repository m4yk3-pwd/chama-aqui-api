package com.chamaaqui.api.model.moderacao.dto;

import org.springframework.data.domain.Pageable;

import com.chamaaqui.api.model.moderacao.enums.AlvoModeracaoEnum;

public record ListagemModeracoesDTO(
        AlvoModeracaoEnum alvo,
        Pageable pageable
) {
}
