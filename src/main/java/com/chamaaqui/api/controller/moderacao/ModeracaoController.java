package com.chamaaqui.api.controller.moderacao;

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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.chamaaqui.api.application.moderacao.ListarModeracoesUseCase;
import com.chamaaqui.api.application.moderacao.ModerarAvaliacaoUseCase;
import com.chamaaqui.api.application.moderacao.ModerarPrestadorUseCase;
import com.chamaaqui.api.config.exception.handler.ErrorMessage;
import com.chamaaqui.api.config.openapi.OpenApiConfig;
import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.moderacao.dto.ListagemModeracoesDTO;
import com.chamaaqui.api.model.moderacao.dto.ModeracaoDTO;
import com.chamaaqui.api.model.moderacao.dto.ModeracaoRequestDTO;
import com.chamaaqui.api.model.moderacao.dto.ModeracaoResponseDTO;
import com.chamaaqui.api.model.moderacao.enums.AcaoModeracaoEnum;
import com.chamaaqui.api.model.moderacao.enums.AlvoModeracaoEnum;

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
@RequestMapping("/admin")
@RequiredArgsConstructor
@Tag(name = "Moderação", description = "Remoção e restauração de avaliações e perfis pelo administrador (RF25, RN12).")
@SecurityRequirement(name = OpenApiConfig.SEGURANCA_BEARER)
@ApiResponses({
        @ApiResponse(responseCode = "401", description = "Access token ausente, inválido ou expirado.",
                content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
        @ApiResponse(responseCode = "403", description = "Usuário não é administrador.",
                content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
})
public class ModeracaoController {

    private final ModerarAvaliacaoUseCase moderarAvaliacaoUseCase;
    private final ModerarPrestadorUseCase moderarPrestadorUseCase;
    private final ListarModeracoesUseCase listarModeracoesUseCase;

    @Operation(
            summary = "Remover avaliação",
            description = "Oculta uma avaliação que viola as regras da plataforma: ela some do perfil do prestador "
                    + "e deixa de contar na nota média (RF25, RN07). O motivo é opcional e fica no histórico.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Avaliação removida."),
            @ApiResponse(responseCode = "400", description = "Avaliação já removida ou motivo inválido.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "404", description = "Avaliação não encontrada.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PatchMapping("/avaliacoes/{id}/remover")
    public ResponseEntity<Void> removerAvaliacao(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado administrador,
            @Parameter(description = "Id da avaliação.") @PathVariable UUID id,
            @Valid @RequestBody(required = false) ModeracaoRequestDTO dados) {
        moderarAvaliacaoUseCase.execute(moderacao(administrador, id, AcaoModeracaoEnum.REMOVER, dados));
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Restaurar avaliação",
            description = "Desfaz a remoção de uma avaliação: ela volta ao perfil e à nota média do prestador.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Avaliação restaurada."),
            @ApiResponse(responseCode = "400", description = "Avaliação não está removida ou motivo inválido.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "404", description = "Avaliação não encontrada.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PatchMapping("/avaliacoes/{id}/restaurar")
    public ResponseEntity<Void> restaurarAvaliacao(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado administrador,
            @Parameter(description = "Id da avaliação.") @PathVariable UUID id,
            @Valid @RequestBody(required = false) ModeracaoRequestDTO dados) {
        moderarAvaliacaoUseCase.execute(moderacao(administrador, id, AcaoModeracaoEnum.RESTAURAR, dados));
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Remover perfil de prestador",
            description = "Oculta um perfil que viola as regras da plataforma: ele some da busca, do perfil público "
                    + "e dos favoritos, e não pode mais receber novas solicitações (RF25, RN12). "
                    + "A conta continua ativa; para bloquear o acesso, suspenda a conta em /admin/usuarios.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Perfil removido."),
            @ApiResponse(responseCode = "400", description = "Perfil já removido ou motivo inválido.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "404", description = "Perfil de prestador não encontrado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PatchMapping("/prestadores/{id}/remover")
    public ResponseEntity<Void> removerPrestador(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado administrador,
            @Parameter(description = "Id do perfil de prestador.") @PathVariable UUID id,
            @Valid @RequestBody(required = false) ModeracaoRequestDTO dados) {
        moderarPrestadorUseCase.execute(moderacao(administrador, id, AcaoModeracaoEnum.REMOVER, dados));
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Restaurar perfil de prestador",
            description = "Desfaz a remoção de um perfil: ele volta a aparecer se a conta estiver ativa.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Perfil restaurado."),
            @ApiResponse(responseCode = "400", description = "Perfil não está removido ou motivo inválido.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "404", description = "Perfil de prestador não encontrado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PatchMapping("/prestadores/{id}/restaurar")
    public ResponseEntity<Void> restaurarPrestador(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado administrador,
            @Parameter(description = "Id do perfil de prestador.") @PathVariable UUID id,
            @Valid @RequestBody(required = false) ModeracaoRequestDTO dados) {
        moderarPrestadorUseCase.execute(moderacao(administrador, id, AcaoModeracaoEnum.RESTAURAR, dados));
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Histórico de moderação",
            description = "Lista paginada das ações de moderação, da mais recente para a mais antiga, incluindo "
                    + "suspensões e reativações de contas. O parâmetro 'sort' é ignorado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página do histórico."),
            @ApiResponse(responseCode = "400", description = "Filtro inválido.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @GetMapping("/moderacoes")
    public ResponseEntity<Page<ModeracaoResponseDTO>> listar(
            @Parameter(description = "Filtra pelo tipo de alvo.") @RequestParam(required = false) AlvoModeracaoEnum alvo,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(listarModeracoesUseCase.execute(new ListagemModeracoesDTO(alvo, pageable)));
    }

    private ModeracaoDTO moderacao(UsuarioAutenticado administrador, UUID alvoId, AcaoModeracaoEnum acao,
                                   ModeracaoRequestDTO dados) {
        return new ModeracaoDTO(administrador.getId(), alvoId, acao, dados == null ? null : dados.motivo());
    }
}
