package com.chamaaqui.api.model.usuario.dto;

import com.chamaaqui.api.model.usuario.enums.TipoPerfilCadastroEnum;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para cadastro de um novo cliente ou prestador.")
public record CadastroUsuarioRequestDTO(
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

        @Schema(description = "Senha de acesso. É armazenada apenas como hash BCrypt.", example = "senhaSegura123",
                requiredMode = Schema.RequiredMode.REQUIRED, minLength = 8, maxLength = 72,
                accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank(message = "A senha é obrigatória.")
        @Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres.")
        String senha,

        @Schema(description = "Telefone de contato.", example = "31999999999", maxLength = 20)
        @Size(max = 20, message = "O telefone deve ter no máximo 20 caracteres.")
        String telefone,

        @Schema(description = "Tipo de perfil da conta. Administradores são criados internamente.", example = "CLIENTE",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "O tipo de perfil é obrigatório.")
        TipoPerfilCadastroEnum tipoPerfil,

        @Schema(description = "Indica que o usuário aceitou os termos de uso. Deve ser true.", example = "true",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "É preciso aceitar os termos de uso.")
        @AssertTrue(message = "É preciso aceitar os termos de uso.")
        Boolean aceiteTermos
) {
}
