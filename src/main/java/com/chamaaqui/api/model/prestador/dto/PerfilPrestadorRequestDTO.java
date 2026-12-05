package com.chamaaqui.api.model.prestador.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.chamaaqui.api.model.contatoprestador.dto.ContatoPrestadorRequestDTO;
import com.chamaaqui.api.model.disponibilidade.dto.DisponibilidadeRequestDTO;
import com.chamaaqui.api.model.servico.dto.ServicoRequestDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Perfil profissional do prestador. As listas substituem integralmente as que já existirem.")
public record PerfilPrestadorRequestDTO(
        @Schema(description = "Nome exibido no perfil.", example = "João Eletricista",
                requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 150)
        @NotBlank(message = "O nome profissional é obrigatório.")
        @Size(max = 150, message = "O nome profissional deve ter no máximo 150 caracteres.")
        String nomeProfissional,

        @Schema(description = "Apresentação do profissional.", example = "Eletricista residencial há 10 anos.",
                maxLength = 2000)
        @Size(max = 2000, message = "A descrição deve ter no máximo 2000 caracteres.")
        String descricao,

        @Schema(description = "Tempo de experiência, em anos.", example = "10")
        @Min(value = 0, message = "Os anos de experiência não podem ser negativos.")
        @Max(value = 80, message = "Os anos de experiência devem ser no máximo 80.")
        Short anosExperiencia,

        @Schema(description = "Id da cidade-base do prestador (ver GET /estados/{sigla}/cidades).",
                example = "3fa85f64-5717-4562-b3fc-2c963f66afa6", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "A cidade é obrigatória.")
        UUID cidadeId,

        @Schema(description = "Latitude do ponto de atendimento. Informar junto com a longitude.", example = "-20.385700")
        @DecimalMin(value = "-90.0", message = "Latitude inválida.")
        @DecimalMax(value = "90.0", message = "Latitude inválida.")
        BigDecimal latitude,

        @Schema(description = "Longitude do ponto de atendimento. Informar junto com a latitude.", example = "-43.503500")
        @DecimalMin(value = "-180.0", message = "Longitude inválida.")
        @DecimalMax(value = "180.0", message = "Longitude inválida.")
        BigDecimal longitude,

        @Schema(description = "Raio de atendimento a partir do ponto informado, em km.", example = "15")
        @DecimalMin(value = "0.1", message = "O raio de atendimento deve ser maior que zero.")
        @DecimalMax(value = "9999.9", message = "O raio de atendimento deve ser no máximo 9999,9 km.")
        BigDecimal raioAtendimentoKm,

        @Schema(description = "Ids das categorias atendidas (ver GET /categorias).", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotEmpty(message = "Informe ao menos uma categoria.")
        @Size(max = 10, message = "Informe no máximo 10 categorias.")
        Set<@NotNull UUID> categoriaIds,

        @Schema(description = "Ids das cidades em que o prestador atende.", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotEmpty(message = "Informe ao menos uma cidade de atuação.")
        @Size(max = 50, message = "Informe no máximo 50 cidades de atuação.")
        Set<@NotNull UUID> regiaoCidadeIds,

        @Schema(description = "Formas de contato.", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotEmpty(message = "Informe ao menos uma forma de contato.")
        @Size(max = 10, message = "Informe no máximo 10 formas de contato.")
        List<@Valid @NotNull ContatoPrestadorRequestDTO> contatos,

        @Schema(description = "Serviços oferecidos.")
        @Size(max = 30, message = "Informe no máximo 30 serviços.")
        List<@Valid @NotNull ServicoRequestDTO> servicos,

        @Schema(description = "Dias e horários em que costuma atender (RF06). Sem a lista, o perfil fica sem disponibilidade.")
        @Size(max = 21, message = "Informe no máximo 21 faixas de horário.")
        List<@Valid @NotNull DisponibilidadeRequestDTO> disponibilidades
) {
}
