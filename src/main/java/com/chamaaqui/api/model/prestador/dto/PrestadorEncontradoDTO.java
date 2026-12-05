package com.chamaaqui.api.model.prestador.dto;

import java.math.BigDecimal;

import com.chamaaqui.api.model.prestador.PrestadorModel;

public record PrestadorEncontradoDTO(
        PrestadorModel prestador,
        BigDecimal menorPreco,
        Double distanciaKm
) {
}
