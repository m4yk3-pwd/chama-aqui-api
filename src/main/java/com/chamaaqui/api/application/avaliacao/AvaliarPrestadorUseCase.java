package com.chamaaqui.api.application.avaliacao;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.avaliacao.mapper.AvaliacaoMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.avaliacao.AvaliacaoModel;
import com.chamaaqui.api.model.avaliacao.dto.AvaliacaoRequestDTO;
import com.chamaaqui.api.model.avaliacao.dto.AvaliacaoResponseDTO;
import com.chamaaqui.api.model.avaliacao.dto.CriacaoAvaliacaoDTO;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.solicitacao.SolicitacaoModel;
import com.chamaaqui.api.service.avaliacao.AvaliacaoService;
import com.chamaaqui.api.service.prestador.PrestadorService;
import com.chamaaqui.api.service.solicitacao.SolicitacaoService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AvaliarPrestadorUseCase implements IUseCase<CriacaoAvaliacaoDTO, AvaliacaoResponseDTO> {

    private final SolicitacaoService solicitacaoService;
    private final PrestadorService prestadorService;
    private final AvaliacaoService avaliacaoService;
    private final AvaliacaoMapper avaliacaoMapper;

    @Override
    @Transactional
    public AvaliacaoResponseDTO execute(CriacaoAvaliacaoDTO criacao) {
        AvaliacaoRequestDTO dados = criacao.dados();
        SolicitacaoModel solicitacao = solicitacaoService.buscarDoCliente(dados.solicitacaoId(), criacao.clienteId());
        PrestadorModel prestador = prestadorService.buscarComTravaParaAtualizarNota(solicitacao.getPrestador().getId());
        avaliacaoService.validarAvaliavel(solicitacao);

        AvaliacaoModel avaliacao = avaliacaoService.criar(avaliacaoMapper.paraModel(dados, solicitacao, prestador));
        prestadorService.atualizarNota(prestador, avaliacaoService.calcularResumo(prestador.getId()));

        return avaliacaoMapper.paraResponse(avaliacao);
    }
}
