package com.chamaaqui.api.config.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
public class ArmazenamentoIndisponivelException extends RuntimeException {
    public ArmazenamentoIndisponivelException(String message) {
        super(message);
    }

    public ArmazenamentoIndisponivelException(String message, Throwable cause) {
        super(message, cause);
    }
}
