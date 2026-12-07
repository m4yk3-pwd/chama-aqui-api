package com.chamaaqui.api.controller.avaliacao;

import java.util.UUID;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.chamaaqui.api.application.avaliacao.AvaliarPrestadorUseCase;
import com.chamaaqui.api.application.avaliacao.ListarAvaliacoesPrestadorUseCase;
import com.chamaaqui.api.config.exception.handler.ErrorMessage;
import com.chamaaqui.api.config.openapi.OpenApiConfig;
import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.avaliacao.dto.AvaliacaoRequestDTO;
import com.chamaaqui.api.model.avaliacao.dto.AvaliacaoResponseDTO;
import com.chamaaqui.api.model.avaliacao.dto.CriacaoAvaliacaoDTO;
import com.chamaaqui.api.model.avaliacao.dto.ListagemAvaliacoesDTO;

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
@RequiredArgsConstructor
@Tag(name = "Avaliações", description = "Avaliação do prestador após o serviço e listagem pública (RF19, RF20, RN06, RN07).")
public class AvaliacaoController {

    private final AvaliarPrestadorUseCase avaliarPrestadorUseCase;
    private final ListarAvaliacoesPrestadorUseCase listarAvaliacoesPrestadorUseCase;

    @Operation(
            summary = "Avaliar prestador",
            description = "O cliente avalia, com nota de 1 a 5 e comentário opcional, uma solicitação sua já concluída "
                    + "(RF19, RN06). Só uma avaliação por solicitação. A nota média do prestador é recalculada (RF20, RN07).",
            security = @SecurityRequirement(name = OpenApiConfig.SEGURANCA_BEARER))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Avaliação registrada.",
                    content = @Content(schema = @Schema(implementation = AvaliacaoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Campos inválidos ou solicitação ainda não concluída.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "401", description = "Access token ausente, inválido ou expirado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não é cliente.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "404", description = "Solicitação inexistente ou de outro cliente.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "409", description = "A solicitação já foi avaliada.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PostMapping("/avaliacoes")
    public ResponseEntity<AvaliacaoResponseDTO> avaliar(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Valid @RequestBody AvaliacaoRequestDTO dados) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(avaliarPrestadorUseCase.execute(new CriacaoAvaliacaoDTO(usuario.getId(), dados)));
    }

    @Operation(
            summary = "Listar avaliações de um prestador",
            description = "Avaliações do prestador, das mais recentes para as mais antigas (RF07). Não exige autenticação. "
                    + "A nota média e o total ficam no perfil (GET /prestadores/{id}).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de avaliações."),
            @ApiResponse(responseCode = "404", description = "Prestador inexistente, removido ou com conta inativa.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @GetMapping("/prestadores/{id}/avaliacoes")
    public ResponseEntity<Page<AvaliacaoResponseDTO>> listarDoPrestador(
            @Parameter(description = "Id do perfil do prestador.") @PathVariable UUID id,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(listarAvaliacoesPrestadorUseCase.execute(new ListagemAvaliacoesDTO(id, pageable)));
    }
}
