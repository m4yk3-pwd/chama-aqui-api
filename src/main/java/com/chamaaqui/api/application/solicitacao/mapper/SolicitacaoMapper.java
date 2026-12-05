package com.chamaaqui.api.application.solicitacao.mapper;

import org.springframework.stereotype.Component;

import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.servico.ServicoModel;
import com.chamaaqui.api.model.solicitacao.SolicitacaoModel;
import com.chamaaqui.api.model.solicitacao.dto.SolicitacaoRequestDTO;
import com.chamaaqui.api.model.solicitacao.dto.SolicitacaoResponseDTO;
import com.chamaaqui.api.model.usuario.UsuarioModel;

@Component
public class SolicitacaoMapper {

    public SolicitacaoResponseDTO paraResponse(SolicitacaoModel solicitacao, boolean avaliada) {
        return paraResponse(solicitacao, avaliada, null);
    }

    public SolicitacaoResponseDTO paraResponse(SolicitacaoModel solicitacao, boolean avaliada, String linkWhatsapp) {
        UsuarioModel cliente = solicitacao.getUsuario();
        ServicoModel servico = solicitacao.getServico();
        return new SolicitacaoResponseDTO(
                solicitacao.getId(),
                solicitacao.getStatus(),
                solicitacao.getDescricao(),
                solicitacao.getPrestador().getId(),
                solicitacao.getPrestador().getNomeProfissional(),
                servico == null ? null : servico.getId(),
                servico == null ? null : servico.getTitulo(),
                solicitacao.getCategoria() == null ? null : solicitacao.getCategoria().getNome(),
                cliente.getNome(),
                cliente.getEmail(),
                cliente.getTelefone(),
                solicitacao.getCreatedAt(),
                solicitacao.getConcluidaEm(),
                solicitacao.getCanceladaEm(),
                solicitacao.getMotivoCancelamento(),
                avaliada,
                linkWhatsapp);
    }

    public SolicitacaoModel paraModel(SolicitacaoRequestDTO dados, UsuarioModel cliente, PrestadorModel prestador,
                                      ServicoModel servico) {
        SolicitacaoModel solicitacao = new SolicitacaoModel();
        solicitacao.setUsuario(cliente);
        solicitacao.setPrestador(prestador);
        solicitacao.setServico(servico);
        solicitacao.setCategoria(servico == null ? null : servico.getCategoria());
        solicitacao.setDescricao(dados.descricao().trim());
        return solicitacao;
    }
}
