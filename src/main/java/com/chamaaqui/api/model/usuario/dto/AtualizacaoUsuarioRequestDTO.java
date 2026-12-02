package com.chamaaqui.api.model.usuario.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados pessoais editáveis da conta (RF04).")
public record AtualizacaoUsuarioRequestDTO(
        @Schema(description = "Nome completo do usuário.", example = "Maria da Silva",
                requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255)
        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres.")
        String nome,

        @Schema(description = "E-mail de login. Deve ser único entre as contas (RN01).", example = "maria@email.com",
                requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 255)
        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "E-mail inválido.")
        @Size(max = 255, message = "O e-mail deve ter no máximo 255 caracteres.")
        String email,

        @Schema(description = "Telefone de contato. Vazio remove o telefone.", example = "31999999999", maxLength = 20)
        @Size(max = 20, message = "O telefone deve ter no máximo 20 caracteres.")
        String telefone
) {
}
