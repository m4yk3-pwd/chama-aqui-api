package com.chamaaqui.api.config.exception.handler;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FieldErrorDetails {
    private String field;
    private String message;
}
