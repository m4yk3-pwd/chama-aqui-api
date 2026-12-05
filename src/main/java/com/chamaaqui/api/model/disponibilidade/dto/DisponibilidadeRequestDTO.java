package com.chamaaqui.api.model.disponibilidade.dto;

import java.time.LocalTime;

import com.chamaaqui.api.model.disponibilidade.enums.DiaSemanaEnum;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Faixa de horário em que o prestador costuma atender em um dia da semana.")
public record DisponibilidadeRequestDTO(
        @Schema(description = "Dia da semana.", example = "SEGUNDA", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "O dia da disponibilidade é obrigatório.")
        DiaSemanaEnum dia,

        @Schema(description = "Início do atendimento (HH:mm).", type = "string", example = "08:00",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "A hora de início é obrigatória.")
        LocalTime horaInicio,

        @Schema(description = "Fim do atendimento (HH:mm). Deve ser depois do início.", type = "string",
                example = "18:00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "A hora de fim é obrigatória.")
        LocalTime horaFim
) {
}
