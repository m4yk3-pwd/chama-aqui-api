package com.chamaaqui.api.application.solicitacao;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.solicitacao.mapper.SolicitacaoMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.solicitacao.SolicitacaoModel;
import com.chamaaqui.api.model.solicitacao.dto.AcaoSolicitacaoDTO;
import com.chamaaqui.api.model.solicitacao.dto.SolicitacaoResponseDTO;
import com.chamaaqui.api.service.avaliacao.AvaliacaoService;
import com.chamaaqui.api.service.solicitacao.SolicitacaoService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class BuscarSolicitacaoUseCase implements IUseCase<AcaoSolicitacaoDTO, SolicitacaoResponseDTO> {

    private final SolicitacaoService solicitacaoService;
    private final AvaliacaoService avaliacaoService;
    private final SolicitacaoMapper solicitacaoMapper;

    @Override
    @Transactional(readOnly = true)
    public SolicitacaoResponseDTO execute(AcaoSolicitacaoDTO consulta) {
        SolicitacaoModel solicitacao = solicitacaoService.buscarDoParticipante(consulta.solicitacaoId(), consulta.usuarioId());
        return solicitacaoMapper.paraResponse(solicitacao, avaliacaoService.foiAvaliada(solicitacao.getId()));
    }
}
