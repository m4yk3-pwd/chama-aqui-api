package com.chamaaqui.api.application.avaliacao.mapper;

import static com.chamaaqui.api.common.mapper.MapperUtils.textoOpcional;

import org.springframework.stereotype.Component;

import com.chamaaqui.api.model.avaliacao.AvaliacaoModel;
import com.chamaaqui.api.model.avaliacao.dto.AvaliacaoRequestDTO;
import com.chamaaqui.api.model.avaliacao.dto.AvaliacaoResponseDTO;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.servico.ServicoModel;
import com.chamaaqui.api.model.solicitacao.SolicitacaoModel;

@Component
public class AvaliacaoMapper {

    public AvaliacaoResponseDTO paraResponse(AvaliacaoModel avaliacao) {
        ServicoModel servico = avaliacao.getSolicitacao().getServico();
        return new AvaliacaoResponseDTO(
                avaliacao.getId(),
                avaliacao.getNota(),
                avaliacao.getComentario(),
                primeiroNome(avaliacao.getUsuario().getNome()),
                servico == null ? null : servico.getTitulo(),
                avaliacao.getCreatedAt());
    }

    public AvaliacaoModel paraModel(AvaliacaoRequestDTO dados, SolicitacaoModel solicitacao, PrestadorModel prestador) {
        AvaliacaoModel avaliacao = new AvaliacaoModel();
        avaliacao.setSolicitacao(solicitacao);
        avaliacao.setUsuario(solicitacao.getUsuario());
        avaliacao.setPrestador(prestador);
        avaliacao.setNota(dados.nota().shortValue());
        avaliacao.setComentario(textoOpcional(dados.comentario()));
        return avaliacao;
    }

    private String primeiroNome(String nome) {
        return nome == null ? null : nome.trim().split("\\s+")[0];
    }
}
