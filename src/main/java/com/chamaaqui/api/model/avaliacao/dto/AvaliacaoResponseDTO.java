package com.chamaaqui.api.model.avaliacao.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Avaliação de um prestador.")
public record AvaliacaoResponseDTO(
        @Schema(description = "Identificador da avaliação.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,

        @Schema(description = "Nota de 1 a 5.", example = "5")
        Short nota,

        @Schema(description = "Comentário do cliente.", example = "Pontual e caprichoso.")
        String comentario,

        @Schema(description = "Primeiro nome de quem avaliou.", example = "Maria")
        String autor,

        @Schema(description = "Serviço avaliado, quando a solicitação indicou um.", example = "Instalação de chuveiro")
        String servicoTitulo,

        @Schema(description = "Data e hora da avaliação.")
        LocalDateTime avaliadaEm
) {
}
