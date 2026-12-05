package com.chamaaqui.api.controller.solicitacao;

import java.util.UUID;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.chamaaqui.api.application.solicitacao.BuscarSolicitacaoUseCase;
import com.chamaaqui.api.application.solicitacao.CancelarSolicitacaoUseCase;
import com.chamaaqui.api.application.solicitacao.ConcluirSolicitacaoUseCase;
import com.chamaaqui.api.application.solicitacao.CriarSolicitacaoUseCase;
import com.chamaaqui.api.application.solicitacao.ListarSolicitacoesEnviadasUseCase;
import com.chamaaqui.api.application.solicitacao.ListarSolicitacoesRecebidasUseCase;
import com.chamaaqui.api.config.exception.handler.ErrorMessage;
import com.chamaaqui.api.config.openapi.OpenApiConfig;
import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.solicitacao.StatusSolicitacaoEnum;
import com.chamaaqui.api.model.solicitacao.dto.AcaoSolicitacaoDTO;
import com.chamaaqui.api.model.solicitacao.dto.CancelamentoSolicitacaoDTO;
import com.chamaaqui.api.model.solicitacao.dto.CancelamentoSolicitacaoRequestDTO;
import com.chamaaqui.api.model.solicitacao.dto.CriacaoSolicitacaoDTO;
import com.chamaaqui.api.model.solicitacao.dto.ListagemSolicitacoesDTO;
import com.chamaaqui.api.model.solicitacao.dto.SolicitacaoRequestDTO;
import com.chamaaqui.api.model.solicitacao.dto.SolicitacaoResponseDTO;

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
@RequestMapping("/solicitacoes")
@RequiredArgsConstructor
@SecurityRequirement(name = OpenApiConfig.SEGURANCA_BEARER)
@Tag(name = "Solicitações", description = "Pedidos de serviço do cliente ao prestador e seu ciclo de vida (RF14 a RF17, RN04, RN05).")
public class SolicitacaoController {

    private final CriarSolicitacaoUseCase criarSolicitacaoUseCase;
    private final ListarSolicitacoesEnviadasUseCase listarSolicitacoesEnviadasUseCase;
    private final ListarSolicitacoesRecebidasUseCase listarSolicitacoesRecebidasUseCase;
    private final BuscarSolicitacaoUseCase buscarSolicitacaoUseCase;
    private final ConcluirSolicitacaoUseCase concluirSolicitacaoUseCase;
    private final CancelarSolicitacaoUseCase cancelarSolicitacaoUseCase;

    @Operation(
            summary = "Solicitar serviço",
            description = "O cliente logado pede um serviço a um prestador (RF14). A solicitação começa com status "
                    + "SOLICITADA e aparece na lista de recebidas do prestador. A resposta traz o 'linkWhatsapp': "
                    + "o front abre esse link para o cliente enviar ao WhatsApp do prestador uma mensagem padrão "
                    + "com a descrição do pedido. Se o prestador não tiver WhatsApp, o link vem nulo e o front "
                    + "deve mostrar os outros contatos do perfil.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Solicitação criada.",
                    content = @Content(schema = @Schema(implementation = SolicitacaoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Campos inválidos ou serviço que não é do prestador.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "401", description = "Access token ausente, inválido ou expirado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não é cliente.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "404", description = "Prestador inexistente, removido ou com conta inativa.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PostMapping
    public ResponseEntity<SolicitacaoResponseDTO> solicitar(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Valid @RequestBody SolicitacaoRequestDTO dados) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(criarSolicitacaoUseCase.execute(new CriacaoSolicitacaoDTO(usuario.getId(), dados)));
    }

    @Operation(
            summary = "Listar minhas solicitações",
            description = "Histórico paginado das solicitações feitas pelo cliente logado, das mais recentes para as mais antigas (RF16).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de solicitações enviadas."),
            @ApiResponse(responseCode = "401", description = "Access token ausente, inválido ou expirado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não é cliente.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @GetMapping("/enviadas")
    public ResponseEntity<Page<SolicitacaoResponseDTO>> listarEnviadas(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Parameter(description = "Filtra por status.") @RequestParam(required = false) StatusSolicitacaoEnum status,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(listarSolicitacoesEnviadasUseCase.execute(
                new ListagemSolicitacoesDTO(usuario.getId(), status, pageable)));
    }

    @Operation(
            summary = "Listar solicitações recebidas",
            description = "Solicitações recebidas pelo prestador logado, das mais recentes para as mais antigas, "
                    + "com os dados de contato do cliente (RF15, RF16, RN11).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de solicitações recebidas."),
            @ApiResponse(responseCode = "401", description = "Access token ausente, inválido ou expirado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não é prestador.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "404", description = "O prestador ainda não criou o perfil.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @GetMapping("/recebidas")
    public ResponseEntity<Page<SolicitacaoResponseDTO>> listarRecebidas(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Parameter(description = "Filtra por status.") @RequestParam(required = false) StatusSolicitacaoEnum status,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(listarSolicitacoesRecebidasUseCase.execute(
                new ListagemSolicitacoesDTO(usuario.getId(), status, pageable)));
    }

    @Operation(
            summary = "Ver solicitação",
            description = "Detalhe de uma solicitação. Só o cliente que a fez e o prestador que a recebeu têm acesso (RF16).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Solicitação encontrada.",
                    content = @Content(schema = @Schema(implementation = SolicitacaoResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Access token ausente, inválido ou expirado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "404", description = "Solicitação inexistente ou de outro usuário.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<SolicitacaoResponseDTO> buscar(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Parameter(description = "Id da solicitação.") @PathVariable UUID id) {
        return ResponseEntity.ok(buscarSolicitacaoUseCase.execute(new AcaoSolicitacaoDTO(id, usuario.getId())));
    }

    @Operation(
            summary = "Concluir solicitação",
            description = "O prestador marca como concluída uma solicitação recebida com status SOLICITADA (RF15, RN05).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Solicitação concluída.",
                    content = @Content(schema = @Schema(implementation = SolicitacaoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "A solicitação já foi concluída ou cancelada.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "401", description = "Access token ausente, inválido ou expirado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não é prestador.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "404", description = "Solicitação inexistente ou recebida por outro prestador.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PatchMapping("/{id}/concluir")
    public ResponseEntity<SolicitacaoResponseDTO> concluir(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Parameter(description = "Id da solicitação.") @PathVariable UUID id) {
        return ResponseEntity.ok(concluirSolicitacaoUseCase.execute(new AcaoSolicitacaoDTO(id, usuario.getId())));
    }

    @Operation(
            summary = "Cancelar solicitação",
            description = "O cliente cancela uma solicitação que ainda não foi concluída (RF17, RN05). O motivo é opcional.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Solicitação cancelada.",
                    content = @Content(schema = @Schema(implementation = SolicitacaoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "A solicitação já foi concluída ou cancelada, ou motivo inválido.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "401", description = "Access token ausente, inválido ou expirado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não é cliente.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "404", description = "Solicitação inexistente ou de outro cliente.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<SolicitacaoResponseDTO> cancelar(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Parameter(description = "Id da solicitação.") @PathVariable UUID id,
            @Valid @RequestBody(required = false) CancelamentoSolicitacaoRequestDTO dados) {
        String motivo = dados == null ? null : dados.motivo();
        return ResponseEntity.ok(cancelarSolicitacaoUseCase.execute(
                new CancelamentoSolicitacaoDTO(id, usuario.getId(), motivo)));
    }
}
