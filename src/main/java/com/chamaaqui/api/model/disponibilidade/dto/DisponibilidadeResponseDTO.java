package com.chamaaqui.api.model.disponibilidade.dto;

import java.time.LocalTime;

import com.chamaaqui.api.model.disponibilidade.enums.DiaSemanaEnum;
import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Faixa de horário em que o prestador costuma atender (informativa, RN14).")
public record DisponibilidadeResponseDTO(
        @Schema(description = "Dia da semana.", example = "SEGUNDA")
        DiaSemanaEnum dia,

        @Schema(description = "Início do atendimento.", type = "string", example = "08:00")
        @JsonFormat(pattern = "HH:mm")
        LocalTime horaInicio,

        @Schema(description = "Fim do atendimento.", type = "string", example = "18:00")
        @JsonFormat(pattern = "HH:mm")
        LocalTime horaFim
) {
}
