package com.chamaaqui.api.model.fotoprestador.dto;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Foto do trabalho do prestador.")
public record FotoPrestadorResponseDTO(
        @Schema(description = "Identificador da foto.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,

        @Schema(description = "URL pública da imagem.",
                example = "https://imagens.chamaaqui.com.br/prestadores/3fa85f64-5717-4562-b3fc-2c963f66afa6.jpg")
        String url,

        @Schema(description = "Descrição da imagem para leitores de tela (RNF03).", example = "Quadro de energia instalado")
        String textoAlternativo,

        @Schema(description = "Posição da foto na galeria, a partir de 0.", example = "0")
        Short ordem
) {
}
