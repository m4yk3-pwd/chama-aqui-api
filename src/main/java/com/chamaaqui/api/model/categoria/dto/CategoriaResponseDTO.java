package com.chamaaqui.api.model.categoria.dto;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Categoria de serviço.")
public record CategoriaResponseDTO(
        @Schema(description = "Identificador da categoria.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,

        @Schema(description = "Nome da categoria.", example = "Casa e manutenção")
        String nome,

        @Schema(description = "Identificador amigável para URLs, gerado a partir do nome.", example = "casa-e-manutencao")
        String slug,

        @Schema(description = "Descrição da categoria.", example = "Eletricistas, encanadores, pedreiros e pequenos reparos.")
        String descricao,

        @Schema(description = "Identificador do ícone exibido no front-end.", example = "ferramentas")
        String icone,

        @Schema(description = "Indica se a categoria está ativa e pode ser escolhida pelos prestadores.", example = "true")
        Boolean ativa
) {
}
