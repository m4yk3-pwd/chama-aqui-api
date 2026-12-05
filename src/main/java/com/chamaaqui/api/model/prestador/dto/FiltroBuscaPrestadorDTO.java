package com.chamaaqui.api.model.prestador.dto;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.UUID;

import com.chamaaqui.api.model.disponibilidade.enums.DiaSemanaEnum;
import com.chamaaqui.api.model.prestador.enums.OrdenacaoBuscaPrestadorEnum;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

public record FiltroBuscaPrestadorDTO(
        @Parameter(description = "Trecho do nome do profissional, do título de um serviço ou do nome de uma categoria.",
                example = "eletric")
        @Size(max = 100, message = "O termo de busca deve ter no máximo 100 caracteres.")
        String termo,

        @Parameter(description = "Id da categoria (ver GET /categorias).")
        UUID categoriaId,

        @Parameter(description = "Id da cidade: retorna prestadores que atendem nela (ver GET /estados/{sigla}/cidades).")
        UUID cidadeId,

        @Parameter(description = "Latitude do cliente, para calcular a distância. Informar junto com a longitude.",
                example = "-20.3857")
        @DecimalMin(value = "-90.0", message = "Latitude inválida.")
        @DecimalMax(value = "90.0", message = "Latitude inválida.")
        BigDecimal latitude,

        @Parameter(description = "Longitude do cliente, para calcular a distância. Informar junto com a latitude.",
                example = "-43.5035")
        @DecimalMin(value = "-180.0", message = "Longitude inválida.")
        @DecimalMax(value = "180.0", message = "Longitude inválida.")
        BigDecimal longitude,

        @Parameter(description = "Distância máxima em km a partir do cliente. Exige latitude e longitude.", example = "20")
        @DecimalMin(value = "0.1", message = "A distância máxima deve ser maior que zero.")
        @DecimalMax(value = "500.0", message = "A distância máxima deve ser de no máximo 500 km.")
        BigDecimal distanciaMaximaKm,

        @Parameter(description = "Nota média mínima (0 a 5).", example = "4")
        @DecimalMin(value = "0.0", message = "A nota mínima deve estar entre 0 e 5.")
        @DecimalMax(value = "5.0", message = "A nota mínima deve estar entre 0 e 5.")
        BigDecimal notaMinima,

        @Parameter(description = "Retorna prestadores com ao menos um serviço de preço inicial até este valor.", example = "150")
        @DecimalMin(value = "0.0", message = "O preço máximo não pode ser negativo.")
        BigDecimal precoMaximo,

        @Parameter(description = "Dia da semana em que o prestador atende (RF06, RF09).", example = "SABADO")
        DiaSemanaEnum dia,

        @Parameter(description = "Horário em que o prestador atende (HH:mm). Com o dia, vale só para aquele dia; "
                + "sem ele, para qualquer dia.", example = "19:00", schema = @Schema(type = "string"))
        LocalTime horario,

        @Parameter(description = "Ordenação. Padrão: DISTANCIA quando latitude/longitude forem informadas; senão, AVALIACAO.")
        OrdenacaoBuscaPrestadorEnum ordenacao
) {
}
