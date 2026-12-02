package com.chamaaqui.api.controller.auth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chamaaqui.api.application.auth.CadastrarUsuarioUseCase;
import com.chamaaqui.api.application.auth.LoginUseCase;
import com.chamaaqui.api.application.auth.RefreshTokenUseCase;
import com.chamaaqui.api.config.exception.handler.ErrorMessage;
import com.chamaaqui.api.config.openapi.OpenApiConfig;
import com.chamaaqui.api.model.usuario.dto.CadastroUsuarioRequestDTO;
import com.chamaaqui.api.model.usuario.dto.LoginRequestDTO;
import com.chamaaqui.api.model.usuario.dto.RefreshTokenRequestDTO;
import com.chamaaqui.api.model.usuario.dto.TokenResponseDTO;
import com.chamaaqui.api.model.usuario.dto.UsuarioCadastradoResponseDTO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Cadastro, login, renovação de tokens e logout.")
public class AuthController {

    private final CadastrarUsuarioUseCase cadastrarUsuarioUseCase;
    private final LoginUseCase loginUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;

    @Operation(
            summary = "Cadastrar usuário",
            description = "Cria uma conta de cliente ou prestador (RF01). A senha é armazenada com hash BCrypt. "
                    + "O perfil ADMINISTRADOR não pode ser escolhido no cadastro.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuário cadastrado.",
                    content = @Content(schema = @Schema(implementation = UsuarioCadastradoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Campos inválidos ou perfil não permitido no cadastro.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "404", description = "Perfil não encontrado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "409", description = "Já existe uma conta com este e-mail.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PostMapping("/cadastro")
    public ResponseEntity<UsuarioCadastradoResponseDTO> cadastrar(@Valid @RequestBody CadastroUsuarioRequestDTO dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cadastrarUsuarioUseCase.execute(dados));
    }

    @Operation(
            summary = "Login",
            description = "Autentica o usuário por e-mail e senha (RF02) e retorna o access token e o refresh token.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login realizado.",
                    content = @Content(schema = @Schema(implementation = TokenResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Campos inválidos.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "401", description = "E-mail ou senha inválidos.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "403", description = "Conta suspensa ou excluída.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(@Valid @RequestBody LoginRequestDTO dados) {
        return ResponseEntity.ok(loginUseCase.execute(dados));
    }

    @Operation(
            summary = "Renovar tokens",
            description = "Gera um novo par de tokens a partir de um refresh token válido. "
                    + "Perfis, permissões e status da conta são relidos do banco.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tokens renovados.",
                    content = @Content(schema = @Schema(implementation = TokenResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Refresh token não informado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "401", description = "Refresh token inválido, expirado ou de outro tipo.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "403", description = "Conta suspensa ou excluída.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PostMapping("/refresh")
    public ResponseEntity<TokenResponseDTO> refresh(@Valid @RequestBody RefreshTokenRequestDTO dados) {
        return ResponseEntity.ok(refreshTokenUseCase.execute(dados));
    }

    @Operation(
            summary = "Logout",
            description = "Encerra a sessão (RF02). Os tokens são stateless: o cliente deve descartar o access "
                    + "token e o refresh token, que continuam válidos até expirar.",
            security = @SecurityRequirement(name = OpenApiConfig.SEGURANCA_BEARER))
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Logout realizado."),
            @ApiResponse(responseCode = "401", description = "Access token ausente, inválido ou expirado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent().build();
    }
}
