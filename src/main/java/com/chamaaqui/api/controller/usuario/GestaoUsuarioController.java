package com.chamaaqui.api.controller.usuario;

import java.util.UUID;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chamaaqui.api.application.usuario.AlterarStatusUsuarioUseCase;
import com.chamaaqui.api.application.usuario.BuscarUsuarioUseCase;
import com.chamaaqui.api.application.usuario.BuscarUsuariosUseCase;
import com.chamaaqui.api.config.exception.handler.ErrorMessage;
import com.chamaaqui.api.config.openapi.OpenApiConfig;
import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.usuario.dto.AlteracaoStatusUsuarioDTO;
import com.chamaaqui.api.model.usuario.dto.BuscaUsuariosDTO;
import com.chamaaqui.api.model.usuario.dto.FiltroBuscaUsuarioDTO;
import com.chamaaqui.api.model.usuario.dto.UsuarioResponseDTO;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/admin/usuarios")
@RequiredArgsConstructor
@Tag(name = "Gestão de usuários", description = "Consulta, suspensão e reativação de contas pelo administrador (RF23).")
@SecurityRequirement(name = OpenApiConfig.SEGURANCA_BEARER)
@ApiResponses({
        @ApiResponse(responseCode = "401", description = "Access token ausente, inválido ou expirado.",
                content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
        @ApiResponse(responseCode = "403", description = "Usuário não é administrador.",
                content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
})
public class GestaoUsuarioController {

    private final BuscarUsuariosUseCase buscarUsuariosUseCase;
    private final BuscarUsuarioUseCase buscarUsuarioUseCase;
    private final AlterarStatusUsuarioUseCase alterarStatusUsuarioUseCase;

    @Operation(
            summary = "Buscar usuários",
            description = "Lista paginada de contas, ordenada por nome, com filtros opcionais por nome/e-mail e situação. "
                    + "O parâmetro 'sort' é ignorado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de usuários."),
            @ApiResponse(responseCode = "400", description = "Filtro inválido.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @GetMapping
    public ResponseEntity<Page<UsuarioResponseDTO>> buscar(
            @ParameterObject @Valid FiltroBuscaUsuarioDTO filtro,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(buscarUsuariosUseCase.execute(new BuscaUsuariosDTO(filtro, pageable)));
    }

    @Operation(summary = "Consultar usuário", description = "Retorna os dados de uma conta pelo id.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário encontrado.",
                    content = @Content(schema = @Schema(implementation = UsuarioResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> consultar(@Parameter(description = "Id do usuário.") @PathVariable UUID id) {
        return ResponseEntity.ok(buscarUsuarioUseCase.execute(id));
    }

    @Operation(
            summary = "Suspender conta",
            description = "Suspende uma conta (RF23, RN12): o usuário não consegue mais entrar nem renovar o token, "
                    + "e o perfil de prestador some das buscas. O administrador não pode suspender a própria conta.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Conta suspensa."),
            @ApiResponse(responseCode = "400", description = "Conta excluída ou do próprio administrador.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PatchMapping("/{id}/suspender")
    public ResponseEntity<Void> suspender(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado administrador,
            @Parameter(description = "Id do usuário.") @PathVariable UUID id) {
        alterarStatusUsuarioUseCase.execute(new AlteracaoStatusUsuarioDTO(administrador.getId(), id, StatusContaEnum.SUSPENSA));
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Reativar conta", description = "Reativa uma conta suspensa (RF23).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Conta reativada."),
            @ApiResponse(responseCode = "400", description = "Conta excluída ou do próprio administrador.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PatchMapping("/{id}/reativar")
    public ResponseEntity<Void> reativar(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado administrador,
            @Parameter(description = "Id do usuário.") @PathVariable UUID id) {
        alterarStatusUsuarioUseCase.execute(new AlteracaoStatusUsuarioDTO(administrador.getId(), id, StatusContaEnum.ATIVA));
        return ResponseEntity.noContent().build();
    }
}
