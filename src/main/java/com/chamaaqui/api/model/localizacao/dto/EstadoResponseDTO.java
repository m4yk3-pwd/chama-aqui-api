package com.chamaaqui.api.model.localizacao.dto;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Estado (unidade federativa), conforme o IBGE.")
public record EstadoResponseDTO(
        @Schema(description = "Identificador do estado.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,

        @Schema(description = "Código do estado no IBGE.", example = "31")
        Short codigoIbge,

        @Schema(description = "Sigla da UF.", example = "MG")
        String sigla,

        @Schema(description = "Nome do estado.", example = "Minas Gerais")
        String nome
) {
}
