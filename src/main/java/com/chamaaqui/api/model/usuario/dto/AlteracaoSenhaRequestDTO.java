package com.chamaaqui.api.model.usuario.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Troca de senha do usuário logado.")
public record AlteracaoSenhaRequestDTO(
        @Schema(description = "Senha atual da conta.", example = "senhaSegura123",
                requiredMode = Schema.RequiredMode.REQUIRED, accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank(message = "A senha atual é obrigatória.")
        String senhaAtual,

        @Schema(description = "Nova senha. É armazenada apenas como hash BCrypt.", example = "novaSenha456",
                requiredMode = Schema.RequiredMode.REQUIRED, minLength = 8, maxLength = 72,
                accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank(message = "A nova senha é obrigatória.")
        @Size(min = 8, max = 72, message = "A nova senha deve ter entre 8 e 72 caracteres.")
        String novaSenha
) {
}
