package com.chamaaqui.api.model.prestador.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.chamaaqui.api.model.disponibilidade.dto.DisponibilidadeResponseDTO;
import com.chamaaqui.api.model.categoria.dto.CategoriaResponseDTO;
import com.chamaaqui.api.model.contatoprestador.dto.ContatoPrestadorResponseDTO;
import com.chamaaqui.api.model.fotoprestador.dto.FotoPrestadorResponseDTO;
import com.chamaaqui.api.model.localizacao.dto.CidadeResponseDTO;
import com.chamaaqui.api.model.servico.dto.ServicoResponseDTO;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Perfil profissional do prestador.")
public record PerfilPrestadorResponseDTO(
        @Schema(description = "Identificador do perfil do prestador.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,

        @Schema(description = "Nome exibido no perfil.", example = "João Eletricista")
        String nomeProfissional,

        @Schema(description = "URL pública da foto do usuário, quando enviada.",
                example = "https://imagens.chamaaqui.com.br/usuarios/3fa85f64-5717-4562-b3fc-2c963f66afa6.jpg")
        String fotoUrl,

        @Schema(description = "Apresentação do profissional.", example = "Eletricista residencial há 10 anos.")
        String descricao,

        @Schema(description = "Tempo de experiência, em anos.", example = "10")
        Short anosExperiencia,

        @Schema(description = "Cidade-base do prestador.")
        CidadeResponseDTO cidade,

        @Schema(description = "Latitude do ponto de atendimento. Só aparece para o próprio prestador.", example = "-20.385700")
        BigDecimal latitude,

        @Schema(description = "Longitude do ponto de atendimento. Só aparece para o próprio prestador.", example = "-43.503500")
        BigDecimal longitude,

        @Schema(description = "Raio de atendimento, em km.", example = "15")
        BigDecimal raioAtendimentoKm,

        @Schema(description = "Nota média das avaliações (RF20).", example = "4.5")
        BigDecimal notaMedia,

        @Schema(description = "Quantidade de avaliações recebidas.", example = "12")
        Integer totalAvaliacoes,

        @Schema(description = "Categorias atendidas, ordenadas por nome.")
        List<CategoriaResponseDTO> categorias,

        @Schema(description = "Cidades em que o prestador atende, ordenadas por nome.")
        List<CidadeResponseDTO> regioesAtuacao,

        @Schema(description = "Formas de contato, com o principal primeiro.")
        List<ContatoPrestadorResponseDTO> contatos,

        @Schema(description = "Serviços oferecidos, ordenados por título.")
        List<ServicoResponseDTO> servicos,

        @Schema(description = "Fotos dos trabalhos, na ordem da galeria.")
        List<FotoPrestadorResponseDTO> fotos,

        @Schema(description = "Dias e horários em que costuma atender, por dia da semana e hora de início (RF06).")
        List<DisponibilidadeResponseDTO> disponibilidades
) {
}
