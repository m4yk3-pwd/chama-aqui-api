package com.chamaaqui.api.controller.localizacao;

import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.chamaaqui.api.application.localizacao.ListarCidadesPorEstadoUseCase;
import com.chamaaqui.api.application.localizacao.ListarEstadosUseCase;
import com.chamaaqui.api.config.exception.handler.ErrorMessage;
import com.chamaaqui.api.model.localizacao.dto.CidadeResponseDTO;
import com.chamaaqui.api.model.localizacao.dto.EstadoResponseDTO;
import com.chamaaqui.api.model.localizacao.dto.FiltroCidadesDTO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@Tag(name = "Localização", description = "Estados e cidades do IBGE, usados no cadastro e na região de atuação.")
public class LocalizacaoController {

    private final ListarEstadosUseCase listarEstadosUseCase;
    private final ListarCidadesPorEstadoUseCase listarCidadesPorEstadoUseCase;

    @Operation(
            summary = "Listar estados",
            description = "Lista os 27 estados (UFs), ordenados por nome. Não exige autenticação.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de estados.",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = EstadoResponseDTO.class))))
    })
    @GetMapping("/estados")
    public ResponseEntity<List<EstadoResponseDTO>> listarEstados() {
        return ResponseEntity.ok(listarEstadosUseCase.execute(null));
    }

    @Operation(
            summary = "Listar cidades de um estado",
            description = "Lista paginada das cidades da UF, ordenada por nome, com filtro opcional por trecho do nome. "
                    + "Não exige autenticação.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de cidades."),
            @ApiResponse(responseCode = "404", description = "Estado não encontrado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @GetMapping("/estados/{sigla}/cidades")
    public ResponseEntity<Page<CidadeResponseDTO>> listarCidades(
            @Parameter(description = "Sigla da UF.", example = "MG") @PathVariable String sigla,
            @Parameter(description = "Trecho do nome da cidade (não diferencia maiúsculas).", example = "ouro")
            @RequestParam(required = false) String nome,
            @ParameterObject @PageableDefault(size = 20, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(listarCidadesPorEstadoUseCase.execute(new FiltroCidadesDTO(sigla, nome, pageable)));
    }
}
