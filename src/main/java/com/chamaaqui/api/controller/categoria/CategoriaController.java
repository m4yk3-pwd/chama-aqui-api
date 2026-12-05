package com.chamaaqui.api.controller.categoria;

import java.util.UUID;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.chamaaqui.api.application.categoria.AlterarStatusCategoriaUseCase;
import com.chamaaqui.api.application.categoria.AtualizarCategoriaUseCase;
import com.chamaaqui.api.application.categoria.BuscarCategoriaUseCase;
import com.chamaaqui.api.application.categoria.CadastrarCategoriaUseCase;
import com.chamaaqui.api.application.categoria.ListarCategoriasAtivasUseCase;
import com.chamaaqui.api.application.categoria.ListarTodasCategoriasUseCase;
import com.chamaaqui.api.config.exception.handler.ErrorMessage;
import com.chamaaqui.api.config.openapi.OpenApiConfig;
import com.chamaaqui.api.model.categoria.dto.AlteracaoStatusCategoriaDTO;
import com.chamaaqui.api.model.categoria.dto.AtualizacaoCategoriaDTO;
import com.chamaaqui.api.model.categoria.dto.CategoriaRequestDTO;
import com.chamaaqui.api.model.categoria.dto.CategoriaResponseDTO;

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
@Tag(name = "Categorias", description = "Consulta pública e gestão administrativa das categorias de serviço.")
public class CategoriaController {

    private static final String SOMENTE_ADMINISTRADOR = "hasRole('ADMINISTRADOR')";

    private final ListarCategoriasAtivasUseCase listarCategoriasAtivasUseCase;
    private final ListarTodasCategoriasUseCase listarTodasCategoriasUseCase;
    private final BuscarCategoriaUseCase buscarCategoriaUseCase;
    private final CadastrarCategoriaUseCase cadastrarCategoriaUseCase;
    private final AtualizarCategoriaUseCase atualizarCategoriaUseCase;
    private final AlterarStatusCategoriaUseCase alterarStatusCategoriaUseCase;

    @Operation(
            summary = "Listar categorias ativas",
            description = "Lista paginada das categorias ativas, ordenada por nome (RF10). Não exige autenticação.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de categorias ativas.")
    })
    @GetMapping("/categorias")
    public ResponseEntity<Page<CategoriaResponseDTO>> listarAtivas(
            @ParameterObject @PageableDefault(size = 20, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(listarCategoriasAtivasUseCase.execute(pageable));
    }

    @Operation(
            summary = "Buscar categoria",
            description = "Retorna os dados de uma categoria pelo id. Não exige autenticação.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoria encontrada.",
                    content = @Content(schema = @Schema(implementation = CategoriaResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Categoria não encontrada.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @GetMapping("/categorias/{id}")
    public ResponseEntity<CategoriaResponseDTO> buscar(
            @Parameter(description = "Id da categoria.") @PathVariable UUID id) {
        return ResponseEntity.ok(buscarCategoriaUseCase.execute(id));
    }

    @Operation(
            summary = "Listar todas as categorias",
            description = "Lista paginada de todas as categorias, ativas e inativas, ordenada por nome (RF24).",
            security = @SecurityRequirement(name = OpenApiConfig.SEGURANCA_BEARER))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de categorias."),
            @ApiResponse(responseCode = "401", description = "Access token ausente, inválido ou expirado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não é administrador.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PreAuthorize(SOMENTE_ADMINISTRADOR)
    @GetMapping("/admin/categorias")
    public ResponseEntity<Page<CategoriaResponseDTO>> listarTodas(
            @ParameterObject @PageableDefault(size = 20, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(listarTodasCategoriasUseCase.execute(pageable));
    }

    @Operation(
            summary = "Cadastrar categoria",
            description = "Cadastra uma categoria de serviço (RF24). O slug é gerado a partir do nome.",
            security = @SecurityRequirement(name = OpenApiConfig.SEGURANCA_BEARER))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Categoria cadastrada.",
                    content = @Content(schema = @Schema(implementation = CategoriaResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Campos inválidos.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "401", description = "Access token ausente, inválido ou expirado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não é administrador.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "409", description = "Já existe uma categoria com este nome.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PreAuthorize(SOMENTE_ADMINISTRADOR)
    @PostMapping("/categorias")
    public ResponseEntity<CategoriaResponseDTO> cadastrar(@Valid @RequestBody CategoriaRequestDTO dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cadastrarCategoriaUseCase.execute(dados));
    }

    @Operation(
            summary = "Editar categoria",
            description = "Atualiza nome, descrição e ícone de uma categoria (RF24). O slug é regerado a partir do nome.",
            security = @SecurityRequirement(name = OpenApiConfig.SEGURANCA_BEARER))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoria atualizada.",
                    content = @Content(schema = @Schema(implementation = CategoriaResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Campos inválidos.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "401", description = "Access token ausente, inválido ou expirado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não é administrador.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "404", description = "Categoria não encontrada.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "409", description = "Já existe outra categoria com este nome.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PreAuthorize(SOMENTE_ADMINISTRADOR)
    @PutMapping("/categorias/{id}")
    public ResponseEntity<CategoriaResponseDTO> atualizar(
            @Parameter(description = "Id da categoria.") @PathVariable UUID id,
            @Valid @RequestBody CategoriaRequestDTO dados) {
        return ResponseEntity.ok(atualizarCategoriaUseCase.execute(new AtualizacaoCategoriaDTO(id, dados)));
    }

    @Operation(
            summary = "Desativar categoria",
            description = "Desativa uma categoria (RF24). Ela deixa de aparecer na listagem pública.",
            security = @SecurityRequirement(name = OpenApiConfig.SEGURANCA_BEARER))
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Categoria desativada."),
            @ApiResponse(responseCode = "401", description = "Access token ausente, inválido ou expirado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não é administrador.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "404", description = "Categoria não encontrada.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PreAuthorize(SOMENTE_ADMINISTRADOR)
    @PatchMapping("/categorias/{id}/desativar")
    public ResponseEntity<Void> desativar(@Parameter(description = "Id da categoria.") @PathVariable UUID id) {
        alterarStatusCategoriaUseCase.execute(new AlteracaoStatusCategoriaDTO(id, false));
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Reativar categoria",
            description = "Reativa uma categoria desativada (RF24).",
            security = @SecurityRequirement(name = OpenApiConfig.SEGURANCA_BEARER))
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Categoria reativada."),
            @ApiResponse(responseCode = "401", description = "Access token ausente, inválido ou expirado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não é administrador.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "404", description = "Categoria não encontrada.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PreAuthorize(SOMENTE_ADMINISTRADOR)
    @PatchMapping("/categorias/{id}/ativar")
    public ResponseEntity<Void> ativar(@Parameter(description = "Id da categoria.") @PathVariable UUID id) {
        alterarStatusCategoriaUseCase.execute(new AlteracaoStatusCategoriaDTO(id, true));
        return ResponseEntity.noContent().build();
    }
}
