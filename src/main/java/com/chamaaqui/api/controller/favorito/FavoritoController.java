package com.chamaaqui.api.controller.favorito;

import java.util.List;
import java.util.UUID;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chamaaqui.api.application.favorito.AdicionarFavoritoUseCase;
import com.chamaaqui.api.application.favorito.ListarFavoritosUseCase;
import com.chamaaqui.api.application.favorito.ListarIdsFavoritosUseCase;
import com.chamaaqui.api.application.favorito.RemoverFavoritoUseCase;
import com.chamaaqui.api.config.exception.handler.ErrorMessage;
import com.chamaaqui.api.config.openapi.OpenApiConfig;
import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.favorito.dto.FavoritoDTO;
import com.chamaaqui.api.model.favorito.dto.FavoritoResponseDTO;
import com.chamaaqui.api.model.favorito.dto.ListagemFavoritosDTO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/favoritos")
@RequiredArgsConstructor
@Tag(name = "Favoritos", description = "Lista de prestadores favoritos do cliente (RF21).")
@SecurityRequirement(name = OpenApiConfig.SEGURANCA_BEARER)
@ApiResponses({
        @ApiResponse(responseCode = "401", description = "Access token ausente, inválido ou expirado.",
                content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
        @ApiResponse(responseCode = "403", description = "Usuário não é cliente.",
                content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
})
public class FavoritoController {

    private final AdicionarFavoritoUseCase adicionarFavoritoUseCase;
    private final RemoverFavoritoUseCase removerFavoritoUseCase;
    private final ListarFavoritosUseCase listarFavoritosUseCase;
    private final ListarIdsFavoritosUseCase listarIdsFavoritosUseCase;

    @Operation(
            summary = "Listar meus favoritos",
            description = "Lista paginada dos prestadores favoritados pelo cliente logado, do mais recente para o mais "
                    + "antigo. Prestadores removidos ou com conta inativa não aparecem. O parâmetro 'sort' é ignorado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de favoritos.")
    })
    @GetMapping
    public ResponseEntity<Page<FavoritoResponseDTO>> listar(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(listarFavoritosUseCase.execute(new ListagemFavoritosDTO(usuario.getId(), pageable)));
    }

    @Operation(
            summary = "Listar ids dos meus favoritos",
            description = "Ids dos perfis de prestador favoritados pelo cliente logado, sem paginação. Serve para o front "
                    + "marcar os favoritos na busca e no perfil, que são rotas públicas e não conhecem o usuário.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ids dos prestadores favoritados.")
    })
    @GetMapping("/ids")
    public ResponseEntity<List<UUID>> listarIds(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(listarIdsFavoritosUseCase.execute(usuario.getId()));
    }

    @Operation(
            summary = "Favoritar prestador",
            description = "Adiciona o prestador aos favoritos do cliente logado. Favoritar de novo não tem efeito.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Prestador está nos favoritos."),
            @ApiResponse(responseCode = "404", description = "Prestador inexistente, removido ou com conta inativa.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PutMapping("/{prestadorId}")
    public ResponseEntity<Void> adicionar(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Parameter(description = "Id do perfil do prestador.") @PathVariable UUID prestadorId) {
        adicionarFavoritoUseCase.execute(new FavoritoDTO(usuario.getId(), prestadorId));
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Remover prestador dos favoritos",
            description = "Remove o prestador dos favoritos do cliente logado. Remover um prestador que não está na lista "
                    + "não tem efeito.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Prestador não está mais nos favoritos.")
    })
    @DeleteMapping("/{prestadorId}")
    public ResponseEntity<Void> remover(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Parameter(description = "Id do perfil do prestador.") @PathVariable UUID prestadorId) {
        removerFavoritoUseCase.execute(new FavoritoDTO(usuario.getId(), prestadorId));
        return ResponseEntity.noContent().build();
    }
}
