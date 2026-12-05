package com.chamaaqui.api.application.solicitacao;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.solicitacao.mapper.SolicitacaoMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.servico.ServicoModel;
import com.chamaaqui.api.model.solicitacao.SolicitacaoModel;
import com.chamaaqui.api.model.solicitacao.dto.CriacaoSolicitacaoDTO;
import com.chamaaqui.api.model.solicitacao.dto.SolicitacaoRequestDTO;
import com.chamaaqui.api.model.solicitacao.dto.SolicitacaoResponseDTO;
import com.chamaaqui.api.service.prestador.PrestadorService;
import com.chamaaqui.api.service.servico.ServicoService;
import com.chamaaqui.api.service.solicitacao.SolicitacaoService;
import com.chamaaqui.api.service.usuario.UsuarioService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CriarSolicitacaoUseCase implements IUseCase<CriacaoSolicitacaoDTO, SolicitacaoResponseDTO> {

    private final PrestadorService prestadorService;
    private final ServicoService servicoService;
    private final SolicitacaoService solicitacaoService;
    private final UsuarioService usuarioService;
    private final SolicitacaoMapper solicitacaoMapper;

    @Override
    @Transactional
    public SolicitacaoResponseDTO execute(CriacaoSolicitacaoDTO criacao) {
        SolicitacaoRequestDTO dados = criacao.dados();
        PrestadorModel prestador = prestadorService.buscarPublico(dados.prestadorId());
        ServicoModel servico = dados.servicoId() == null
                ? null
                : servicoService.buscarAtivoDoPrestador(dados.servicoId(), prestador);
        solicitacaoService.validarSolicitante(prestador, criacao.clienteId());

        SolicitacaoModel solicitacao = solicitacaoMapper.paraModel(
                dados, usuarioService.buscarReferencia(criacao.clienteId()), prestador, servico);
        SolicitacaoModel criada = solicitacaoService.criar(solicitacao);
        return solicitacaoMapper.paraResponse(criada, false, solicitacaoService.gerarLinkWhatsapp(criada));
    }
}
