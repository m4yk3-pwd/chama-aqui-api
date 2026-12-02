package com.chamaaqui.api.config.exception.handler;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.ArrayList;
import java.util.List;

@Getter
@Schema(description = "Resposta padrão de erro da API.")
public class ErrorMessage {
    @Schema(description = "Código HTTP.", example = "400")
    private final int code;
    @Schema(description = "Descrição do status HTTP.", example = "Bad Request")
    private final String status;
    @Schema(description = "Mensagem do erro.", example = "Campo(s) inválido(s).")
    private final String message;
    @Schema(description = "Erros de validação por campo (vazio quando não se aplica).")
    private final List<FieldErrorDetails> details = new ArrayList<>();

    public ErrorMessage(HttpStatus status, String message) {
        this.code = status.value();
        this.status = status.getReasonPhrase();
        this.message = message;
    }

    public ErrorMessage(HttpStatus status, String message, BindingResult result) {
        this.code = status.value();
        this.status = status.getReasonPhrase();
        this.message = message;
        addDetails(result);
    }

    private void addDetails(BindingResult result) {
        for (FieldError error : result.getFieldErrors()) {
            this.details.add(new FieldErrorDetails(error.getField(), error.getDefaultMessage()));
        }
    }
}