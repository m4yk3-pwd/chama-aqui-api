package com.chamaaqui.api.application.solicitacao;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.solicitacao.mapper.SolicitacaoMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.solicitacao.dto.CancelamentoSolicitacaoDTO;
import com.chamaaqui.api.model.solicitacao.dto.SolicitacaoResponseDTO;
import com.chamaaqui.api.service.solicitacao.SolicitacaoService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CancelarSolicitacaoUseCase implements IUseCase<CancelamentoSolicitacaoDTO, SolicitacaoResponseDTO> {

    private final SolicitacaoService solicitacaoService;
    private final SolicitacaoMapper solicitacaoMapper;

    @Override
    @Transactional
    public SolicitacaoResponseDTO execute(CancelamentoSolicitacaoDTO cancelamento) {
        return solicitacaoMapper.paraResponse(solicitacaoService.cancelar(
                cancelamento.solicitacaoId(), cancelamento.clienteId(), cancelamento.motivo()), false);
    }
}
