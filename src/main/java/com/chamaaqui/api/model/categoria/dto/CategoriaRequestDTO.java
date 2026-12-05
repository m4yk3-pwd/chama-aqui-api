package com.chamaaqui.api.model.categoria.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para cadastrar ou editar uma categoria de serviço.")
public record CategoriaRequestDTO(
        @Schema(description = "Nome da categoria. Deve ser único; o slug é gerado a partir dele.",
                example = "Casa e manutenção", requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 100)
        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
        String nome,

        @Schema(description = "Descrição da categoria.",
                example = "Eletricistas, encanadores, pedreiros e pequenos reparos.", maxLength = 500)
        @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres.")
        String descricao,

        @Schema(description = "Identificador do ícone exibido no front-end.", example = "ferramentas", maxLength = 100)
        @Size(max = 100, message = "O ícone deve ter no máximo 100 caracteres.")
        String icone
) {
}
