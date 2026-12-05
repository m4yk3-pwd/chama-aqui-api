package com.chamaaqui.api.model.prestador.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.chamaaqui.api.model.localizacao.dto.CidadeResponseDTO;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Prestador encontrado na busca.")
public record PrestadorResumoDTO(
        @Schema(description = "Id do perfil do prestador (ver GET /prestadores/{id}).",
                example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,

        @Schema(description = "Nome exibido no perfil.", example = "João Eletricista")
        String nomeProfissional,

        @Schema(description = "URL pública da foto do usuário, quando enviada.",
                example = "https://imagens.chamaaqui.com.br/usuarios/3fa85f64-5717-4562-b3fc-2c963f66afa6.jpg")
        String fotoUrl,

        @Schema(description = "Cidade-base do prestador.")
        CidadeResponseDTO cidade,

        @Schema(description = "Nota média das avaliações.", example = "4.5")
        BigDecimal notaMedia,

        @Schema(description = "Quantidade de avaliações recebidas.", example = "12")
        Integer totalAvaliacoes,

        @Schema(description = "Nomes das categorias atendidas, em ordem alfabética.")
        List<String> categorias,

        @Schema(description = "Menor preço inicial entre os serviços, quando informado.", example = "80.00")
        BigDecimal menorPreco,

        @Schema(description = "Distância em km até o cliente, quando a localização do cliente e a do prestador forem conhecidas.",
                example = "3.2")
        BigDecimal distanciaKm
) {
}
