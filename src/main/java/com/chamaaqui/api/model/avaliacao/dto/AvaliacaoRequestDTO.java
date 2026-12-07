package com.chamaaqui.api.model.avaliacao.dto;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Avaliação do prestador após uma solicitação concluída.")
public record AvaliacaoRequestDTO(
        @Schema(description = "Id da solicitação concluída que está sendo avaliada.",
                example = "3fa85f64-5717-4562-b3fc-2c963f66afa6", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "A solicitação é obrigatória.")
        UUID solicitacaoId,

        @Schema(description = "Nota inteira de 1 a 5 (RN06).", example = "5", minimum = "1", maximum = "5",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "A nota é obrigatória.")
        @Min(value = 1, message = "A nota deve ser de 1 a 5.")
        @Max(value = 5, message = "A nota deve ser de 1 a 5.")
        Integer nota,

        @Schema(description = "Comentário sobre o atendimento.", example = "Pontual e caprichoso.", maxLength = 1000)
        @Size(max = 1000, message = "O comentário deve ter no máximo 1000 caracteres.")
        String comentario
) {
}
