package com.chamaaqui.api.model.favorito.dto;

import java.time.LocalDateTime;

import com.chamaaqui.api.model.prestador.dto.PrestadorResumoDTO;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Prestador da lista de favoritos do cliente.")
public record FavoritoResponseDTO(
        @Schema(description = "Resumo do prestador, no mesmo formato da busca (sem distância).")
        PrestadorResumoDTO prestador,

        @Schema(description = "Quando o prestador foi favoritado.", example = "2026-12-02T10:30:00")
        LocalDateTime favoritadoEm
) {
}
