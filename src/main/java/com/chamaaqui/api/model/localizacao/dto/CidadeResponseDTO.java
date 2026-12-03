package com.chamaaqui.api.model.localizacao.dto;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Cidade (município), conforme o IBGE.")
public record CidadeResponseDTO(
        @Schema(description = "Identificador da cidade.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,

        @Schema(description = "Código do município no IBGE.", example = "3146107")
        Integer codigoIbge,

        @Schema(description = "Nome da cidade.", example = "Ouro Preto")
        String nome,

        @Schema(description = "Sigla da UF da cidade.", example = "MG")
        String uf
) {
}
