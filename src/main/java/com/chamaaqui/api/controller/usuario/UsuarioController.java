package com.chamaaqui.api.controller.usuario;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.chamaaqui.api.application.usuario.AlterarSenhaUseCase;
import com.chamaaqui.api.application.usuario.AtualizarFotoUsuarioUseCase;
import com.chamaaqui.api.application.usuario.AtualizarUsuarioUseCase;
import com.chamaaqui.api.application.usuario.BuscarUsuarioUseCase;
import com.chamaaqui.api.application.usuario.ExcluirContaUseCase;
import com.chamaaqui.api.application.usuario.RemoverFotoUsuarioUseCase;
import com.chamaaqui.api.config.exception.handler.ErrorMessage;
import com.chamaaqui.api.config.openapi.OpenApiConfig;
import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.usuario.dto.AlteracaoSenhaDTO;
import com.chamaaqui.api.model.usuario.dto.AlteracaoSenhaRequestDTO;
import com.chamaaqui.api.model.usuario.dto.AtualizacaoUsuarioDTO;
import com.chamaaqui.api.model.usuario.dto.AtualizacaoUsuarioRequestDTO;
import com.chamaaqui.api.model.usuario.dto.EnvioFotoUsuarioDTO;
import com.chamaaqui.api.model.usuario.dto.UsuarioResponseDTO;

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
@RequestMapping("/usuarios/me")
@RequiredArgsConstructor
@Tag(name = "Minha conta", description = "Consulta, edição e exclusão da conta do usuário logado (RF04, RNF07).")
@SecurityRequirement(name = OpenApiConfig.SEGURANCA_BEARER)
@ApiResponses({
        @ApiResponse(responseCode = "401", description = "Access token ausente, inválido ou expirado.",
                content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
})
public class UsuarioController {

    private final BuscarUsuarioUseCase buscarUsuarioUseCase;
    private final AtualizarUsuarioUseCase atualizarUsuarioUseCase;
    private final AlterarSenhaUseCase alterarSenhaUseCase;
    private final AtualizarFotoUsuarioUseCase atualizarFotoUsuarioUseCase;
    private final RemoverFotoUsuarioUseCase removerFotoUsuarioUseCase;
    private final ExcluirContaUseCase excluirContaUseCase;

    @Operation(summary = "Ver minha conta", description = "Retorna os dados pessoais do usuário logado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dados da conta.",
                    content = @Content(schema = @Schema(implementation = UsuarioResponseDTO.class)))
    })
    @GetMapping
    public ResponseEntity<UsuarioResponseDTO> buscar(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(buscarUsuarioUseCase.execute(usuario.getId()));
    }

    @Operation(
            summary = "Editar minha conta",
            description = "Atualiza nome, e-mail e telefone do usuário logado (RF04). Depois de trocar o e-mail, "
                    + "use o novo endereço no próximo login.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Conta atualizada.",
                    content = @Content(schema = @Schema(implementation = UsuarioResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Campos inválidos.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "409", description = "O e-mail já é usado por outra conta.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PutMapping
    public ResponseEntity<UsuarioResponseDTO> atualizar(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Valid @RequestBody AtualizacaoUsuarioRequestDTO dados) {
        return ResponseEntity.ok(atualizarUsuarioUseCase.execute(new AtualizacaoUsuarioDTO(usuario.getId(), dados)));
    }

    @Operation(summary = "Trocar minha senha", description = "Troca a senha do usuário logado, confirmando a senha atual.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Senha alterada."),
            @ApiResponse(responseCode = "400", description = "Campos inválidos ou senha atual incorreta.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PatchMapping("/senha")
    public ResponseEntity<Void> alterarSenha(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Valid @RequestBody AlteracaoSenhaRequestDTO dados) {
        alterarSenhaUseCase.execute(new AlteracaoSenhaDTO(usuario.getId(), dados));
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Enviar minha foto",
            description = "Envia ou substitui a foto do usuário logado. Aceita JPEG, PNG ou WebP de até 5 MB. "
                    + "A foto anterior é apagada do armazenamento.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Foto atualizada.",
                    content = @Content(schema = @Schema(implementation = UsuarioResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Arquivo ausente ou formato não suportado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "413", description = "Arquivo maior que 5 MB.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "503", description = "Armazenamento de imagens indisponível ou não configurado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PutMapping(value = "/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UsuarioResponseDTO> atualizarFoto(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Parameter(description = "Imagem JPEG, PNG ou WebP de até 5 MB.") @RequestPart("arquivo") MultipartFile arquivo) {
        return ResponseEntity.ok(atualizarFotoUsuarioUseCase.execute(new EnvioFotoUsuarioDTO(usuario.getId(), arquivo)));
    }

    @Operation(summary = "Remover minha foto", description = "Remove a foto do usuário logado.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Foto removida.")
    })
    @DeleteMapping("/foto")
    public ResponseEntity<Void> removerFoto(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        removerFotoUsuarioUseCase.execute(usuario.getId());
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Excluir minha conta",
            description = "Exclui a conta do usuário logado (RF04, RNF07). Os dados pessoais são apagados e a conta "
                    + "deixa de aparecer nas buscas; solicitações e avaliações já feitas ficam anônimas. "
                    + "O e-mail fica livre para um novo cadastro.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Conta excluída.")
    })
    @DeleteMapping
    public ResponseEntity<Void> excluir(@Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        excluirContaUseCase.execute(usuario.getId());
        return ResponseEntity.noContent().build();
    }
}
