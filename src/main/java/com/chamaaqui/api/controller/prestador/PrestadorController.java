package com.chamaaqui.api.controller.prestador;

import java.util.UUID;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.chamaaqui.api.application.prestador.AdicionarFotoPrestadorUseCase;
import com.chamaaqui.api.application.prestador.BuscarPerfilDoPrestadorUseCase;
import com.chamaaqui.api.application.prestador.BuscarPerfilPublicoPrestadorUseCase;
import com.chamaaqui.api.application.prestador.BuscarPrestadoresUseCase;
import com.chamaaqui.api.application.prestador.RemoverFotoPrestadorUseCase;
import com.chamaaqui.api.application.prestador.SalvarPerfilPrestadorUseCase;
import com.chamaaqui.api.config.exception.handler.ErrorMessage;
import com.chamaaqui.api.config.openapi.OpenApiConfig;
import com.chamaaqui.api.config.security.UsuarioAutenticado;
import com.chamaaqui.api.model.fotoprestador.dto.EnvioFotoPrestadorDTO;
import com.chamaaqui.api.model.fotoprestador.dto.FotoPrestadorResponseDTO;
import com.chamaaqui.api.model.fotoprestador.dto.RemocaoFotoPrestadorDTO;
import com.chamaaqui.api.model.prestador.dto.BuscaPrestadoresDTO;
import com.chamaaqui.api.model.prestador.dto.FiltroBuscaPrestadorDTO;
import com.chamaaqui.api.model.prestador.dto.PerfilPrestadorRequestDTO;
import com.chamaaqui.api.model.prestador.dto.PerfilPrestadorResponseDTO;
import com.chamaaqui.api.model.prestador.dto.PrestadorResumoDTO;
import com.chamaaqui.api.model.prestador.dto.SalvarPerfilPrestadorDTO;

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
@RequestMapping("/prestadores")
@RequiredArgsConstructor
@Tag(name = "Prestadores", description = "Perfil profissional do prestador, com fotos dos trabalhos (RF05, RF07, RF13).")
public class PrestadorController {

    private final SalvarPerfilPrestadorUseCase salvarPerfilPrestadorUseCase;
    private final BuscarPerfilDoPrestadorUseCase buscarPerfilDoPrestadorUseCase;
    private final BuscarPerfilPublicoPrestadorUseCase buscarPerfilPublicoPrestadorUseCase;
    private final BuscarPrestadoresUseCase buscarPrestadoresUseCase;
    private final AdicionarFotoPrestadorUseCase adicionarFotoPrestadorUseCase;
    private final RemoverFotoPrestadorUseCase removerFotoPrestadorUseCase;

    @Operation(
            summary = "Buscar prestadores",
            description = "Busca paginada de prestadores por termo, categoria e cidade de atendimento, com filtros por "
                    + "distância, nota e preço (RF08, RF09). Só retorna perfis completos de contas ativas (RN03). "
                    + "A ordem é definida por 'ordenacao'; o parâmetro 'sort' é ignorado. Não exige autenticação.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de prestadores encontrados."),
            @ApiResponse(responseCode = "400",
                    description = "Filtro inválido, ou distância pedida sem latitude/longitude.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @GetMapping
    public ResponseEntity<Page<PrestadorResumoDTO>> buscar(
            @ParameterObject @Valid FiltroBuscaPrestadorDTO filtro,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(buscarPrestadoresUseCase.execute(new BuscaPrestadoresDTO(filtro, pageable)));
    }

    @Operation(
            summary = "Salvar meu perfil de prestador",
            description = "Cria ou atualiza o perfil profissional do prestador logado (RF05). As listas de categorias, "
                    + "cidades de atuação, contatos e serviços substituem integralmente as anteriores.",
            security = @SecurityRequirement(name = OpenApiConfig.SEGURANCA_BEARER))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Perfil salvo.",
                    content = @Content(schema = @Schema(implementation = PerfilPrestadorResponseDTO.class))),
            @ApiResponse(responseCode = "400",
                    description = "Campos inválidos, categoria/cidade inexistente, contato inválido ou serviço fora das categorias do perfil.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "401", description = "Access token ausente, inválido ou expirado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não é prestador.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PutMapping("/me")
    public ResponseEntity<PerfilPrestadorResponseDTO> salvarMeuPerfil(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Valid @RequestBody PerfilPrestadorRequestDTO dados) {
        return ResponseEntity.ok(salvarPerfilPrestadorUseCase.execute(new SalvarPerfilPrestadorDTO(usuario.getId(), dados)));
    }

    @Operation(
            summary = "Ver meu perfil de prestador",
            description = "Retorna o perfil do prestador logado, incluindo a localização exata. 404 enquanto o perfil não for criado.",
            security = @SecurityRequirement(name = OpenApiConfig.SEGURANCA_BEARER))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Perfil do prestador logado.",
                    content = @Content(schema = @Schema(implementation = PerfilPrestadorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Access token ausente, inválido ou expirado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não é prestador.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "404", description = "Perfil ainda não criado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @GetMapping("/me")
    public ResponseEntity<PerfilPrestadorResponseDTO> buscarMeuPerfil(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(buscarPerfilDoPrestadorUseCase.execute(usuario.getId()));
    }

    @Operation(
            summary = "Ver perfil público de um prestador",
            description = "Perfil público com serviços, nota, cidades de atuação e contatos com link direto (RF07, RF13). "
                    + "Não exige autenticação. A localização exata não é exibida.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Perfil público.",
                    content = @Content(schema = @Schema(implementation = PerfilPrestadorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Prestador inexistente, removido ou com conta inativa.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<PerfilPrestadorResponseDTO> buscarPerfilPublico(
            @Parameter(description = "Id do perfil do prestador.") @PathVariable UUID id) {
        return ResponseEntity.ok(buscarPerfilPublicoPrestadorUseCase.execute(id));
    }

    @Operation(
            summary = "Adicionar foto ao meu perfil",
            description = "Envia uma foto de trabalho para a galeria do prestador logado (RF05). Aceita JPEG, PNG ou WebP "
                    + "de até 5 MB, com no máximo 10 fotos por perfil. O perfil precisa ter sido criado antes.",
            security = @SecurityRequirement(name = OpenApiConfig.SEGURANCA_BEARER))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Foto adicionada.",
                    content = @Content(schema = @Schema(implementation = FotoPrestadorResponseDTO.class))),
            @ApiResponse(responseCode = "400",
                    description = "Arquivo ausente, formato não suportado, texto alternativo longo demais ou limite de fotos atingido.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "401", description = "Access token ausente, inválido ou expirado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não é prestador.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "404", description = "Perfil ainda não criado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "413", description = "Arquivo maior que 5 MB.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "503", description = "Armazenamento de imagens indisponível ou não configurado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @PostMapping(value = "/me/fotos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FotoPrestadorResponseDTO> adicionarFoto(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Parameter(description = "Imagem JPEG, PNG ou WebP de até 5 MB.") @RequestPart("arquivo") MultipartFile arquivo,
            @Parameter(description = "Descrição da imagem para leitores de tela (RNF03), até 255 caracteres.")
            @RequestParam(value = "textoAlternativo", required = false) String textoAlternativo) {
        FotoPrestadorResponseDTO foto = adicionarFotoPrestadorUseCase.execute(
                new EnvioFotoPrestadorDTO(usuario.getId(), arquivo, textoAlternativo));
        return ResponseEntity.status(HttpStatus.CREATED).body(foto);
    }

    @Operation(
            summary = "Remover foto do meu perfil",
            description = "Remove uma foto da galeria do prestador logado e apaga a imagem do armazenamento.",
            security = @SecurityRequirement(name = OpenApiConfig.SEGURANCA_BEARER))
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Foto removida."),
            @ApiResponse(responseCode = "401", description = "Access token ausente, inválido ou expirado.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "403", description = "Usuário não é prestador.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
            @ApiResponse(responseCode = "404", description = "Perfil ou foto não encontrados.",
                    content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
    })
    @DeleteMapping("/me/fotos/{fotoId}")
    public ResponseEntity<Void> removerFoto(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Parameter(description = "Id da foto.") @PathVariable UUID fotoId) {
        removerFotoPrestadorUseCase.execute(new RemocaoFotoPrestadorDTO(usuario.getId(), fotoId));
        return ResponseEntity.noContent().build();
    }
}
