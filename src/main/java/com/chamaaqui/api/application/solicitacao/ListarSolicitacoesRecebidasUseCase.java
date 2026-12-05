package com.chamaaqui.api.application.solicitacao;

import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.solicitacao.mapper.SolicitacaoMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.solicitacao.SolicitacaoModel;
import com.chamaaqui.api.model.solicitacao.dto.ListagemSolicitacoesDTO;
import com.chamaaqui.api.model.solicitacao.dto.SolicitacaoResponseDTO;
import com.chamaaqui.api.service.prestador.PrestadorService;
import com.chamaaqui.api.service.avaliacao.AvaliacaoService;
import com.chamaaqui.api.service.solicitacao.SolicitacaoService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ListarSolicitacoesRecebidasUseCase implements IUseCase<ListagemSolicitacoesDTO, Page<SolicitacaoResponseDTO>> {

    private final PrestadorService prestadorService;
    private final SolicitacaoService solicitacaoService;
    private final AvaliacaoService avaliacaoService;
    private final SolicitacaoMapper solicitacaoMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<SolicitacaoResponseDTO> execute(ListagemSolicitacoesDTO listagem) {
        PrestadorModel prestador = prestadorService.buscarDoUsuario(listagem.usuarioId());
        Page<SolicitacaoModel> solicitacoes = solicitacaoService.listarRecebidas(prestador.getId(), listagem.status(), listagem.pageable());
        Set<UUID> avaliadas = avaliacaoService.filtrarAvaliadas(solicitacoes.map(SolicitacaoModel::getId).getContent());
        return solicitacoes.map(solicitacao -> solicitacaoMapper.paraResponse(solicitacao, avaliadas.contains(solicitacao.getId())));
    }
}
