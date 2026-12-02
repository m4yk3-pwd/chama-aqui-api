package com.chamaaqui.api.config.exception.handler;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Schema(description = "Erro de validação de um campo.")
public class FieldErrorDetails {
    @Schema(description = "Nome do campo inválido.", example = "email")
    private String field;
    @Schema(description = "Mensagem de validação.", example = "E-mail inválido.")
    private String message;
}
