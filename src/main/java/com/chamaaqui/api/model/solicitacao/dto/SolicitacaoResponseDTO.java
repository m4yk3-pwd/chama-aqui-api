package com.chamaaqui.api.model.solicitacao.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.chamaaqui.api.model.solicitacao.StatusSolicitacaoEnum;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Solicitação de serviço. Os dados de contato do cliente só são vistos pelo cliente e pelo prestador da solicitação (RN11).")
public record SolicitacaoResponseDTO(
        @Schema(description = "Identificador da solicitação.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id,

        @Schema(description = "Status atual (RF16).", example = "SOLICITADA")
        StatusSolicitacaoEnum status,

        @Schema(description = "O que o cliente precisa.", example = "Preciso trocar a resistência do chuveiro.")
        String descricao,

        @Schema(description = "Id do perfil do prestador.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID prestadorId,

        @Schema(description = "Nome profissional do prestador.", example = "João Eletricista")
        String prestadorNome,

        @Schema(description = "Id do serviço solicitado, quando informado.", example = "0b9a4a6e-0a8f-4d0f-9c5a-1d2e3f4a5b6c")
        UUID servicoId,

        @Schema(description = "Título do serviço solicitado, quando informado.", example = "Instalação de chuveiro")
        String servicoTitulo,

        @Schema(description = "Categoria do serviço solicitado, quando informado.", example = "Casa e manutenção")
        String categoriaNome,

        @Schema(description = "Nome do cliente.", example = "Maria Souza")
        String clienteNome,

        @Schema(description = "E-mail do cliente.", example = "maria@email.com")
        String clienteEmail,

        @Schema(description = "Telefone do cliente, quando informado.", example = "31988887777")
        String clienteTelefone,

        @Schema(description = "Data e hora da solicitação.")
        LocalDateTime solicitadaEm,

        @Schema(description = "Data e hora da conclusão.")
        LocalDateTime concluidaEm,

        @Schema(description = "Data e hora do cancelamento.")
        LocalDateTime canceladaEm,

        @Schema(description = "Motivo do cancelamento, quando informado.", example = "Consegui resolver sozinho.")
        String motivoCancelamento,

        @Schema(description = "Indica se o cliente já avaliou a solicitação. Só pode ser verdadeiro quando o status é CONCLUIDA.",
                example = "false")
        boolean avaliada,

        @Schema(description = "Link wa.me para o cliente enviar o pedido ao WhatsApp do prestador, com a mensagem "
                + "já escrita (RF14). Vem só na criação e é nulo se o prestador não tiver WhatsApp cadastrado.",
                example = "https://wa.me/5531999998888?text=Ol%C3%A1%2C%20Jo%C3%A3o%20Eletricista!")
        String linkWhatsapp
) {
}
