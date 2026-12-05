package com.chamaaqui.api.model.servico.dto;

import java.math.BigDecimal;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Serviço oferecido pelo prestador.")
public record ServicoRequestDTO(
        @Schema(description = "Id da categoria do serviço. Deve ser uma das categorias do perfil.",
                example = "3fa85f64-5717-4562-b3fc-2c963f66afa6", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "A categoria do serviço é obrigatória.")
        UUID categoriaId,

        @Schema(description = "Título do serviço.", example = "Instalação de chuveiro",
                requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 150)
        @NotBlank(message = "O título do serviço é obrigatório.")
        @Size(max = 150, message = "O título do serviço deve ter no máximo 150 caracteres.")
        String titulo,

        @Schema(description = "Descrição do serviço.", example = "Instalação e troca de resistência.", maxLength = 1000)
        @Size(max = 1000, message = "A descrição do serviço deve ter no máximo 1000 caracteres.")
        String descricao,

        @Schema(description = "Preço inicial, quando informado.", example = "80.00")
        @DecimalMin(value = "0.00", message = "O preço não pode ser negativo.")
        @Digits(integer = 8, fraction = 2, message = "O preço deve ter até 8 dígitos inteiros e 2 decimais.")
        BigDecimal precoAPartirDe,

        @Schema(description = "Unidade do preço.", example = "por visita", maxLength = 50)
        @Size(max = 50, message = "A unidade do preço deve ter no máximo 50 caracteres.")
        String unidadePreco
) {
}
