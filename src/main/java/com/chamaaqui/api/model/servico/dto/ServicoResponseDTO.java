package com.chamaaqui.api.model.servico.dto;

import java.math.BigDecimal;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Serviço oferecido pelo prestador.")
public record ServicoResponseDTO(
        @Schema(description = "Identificador do serviço.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,

        @Schema(description = "Id da categoria do serviço.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID categoriaId,

        @Schema(description = "Nome da categoria do serviço.", example = "Casa e manutenção")
        String categoriaNome,

        @Schema(description = "Título do serviço.", example = "Instalação de chuveiro")
        String titulo,

        @Schema(description = "Descrição do serviço.", example = "Instalação e troca de resistência.")
        String descricao,

        @Schema(description = "Preço inicial, quando informado.", example = "80.00")
        BigDecimal precoAPartirDe,

        @Schema(description = "Unidade do preço.", example = "por visita")
        String unidadePreco
) {
}
