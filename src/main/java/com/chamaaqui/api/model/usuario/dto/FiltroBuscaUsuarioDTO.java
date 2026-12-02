package com.chamaaqui.api.model.usuario.dto;

import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.constraints.Size;

public record FiltroBuscaUsuarioDTO(
        @Parameter(description = "Trecho do nome ou do e-mail do usuário.", example = "maria")
        @Size(max = 100, message = "O termo de busca deve ter no máximo 100 caracteres.")
        String termo,

        @Parameter(description = "Situação da conta.", example = "SUSPENSA")
        StatusContaEnum status
) {
}
