package com.chamaaqui.api.controller.tipocontato;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chamaaqui.api.application.tipocontato.ListarTiposContatoUseCase;
import com.chamaaqui.api.model.tipocontato.dto.TipoContatoResponseDTO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@Tag(name = "Tipos de contato", description = "Tipos de contato aceitos no perfil do prestador.")
public class TipoContatoController {

    private final ListarTiposContatoUseCase listarTiposContatoUseCase;

    @Operation(
            summary = "Listar tipos de contato",
            description = "Lista os tipos de contato ativos, ordenados por nome. Não exige autenticação.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de tipos de contato.",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = TipoContatoResponseDTO.class))))
    })
    @GetMapping("/tipos-contato")
    public ResponseEntity<List<TipoContatoResponseDTO>> listar() {
        return ResponseEntity.ok(listarTiposContatoUseCase.execute(null));
    }
}
