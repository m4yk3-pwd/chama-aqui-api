package com.chamaaqui.api.application.moderacao;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.moderacao.mapper.ModeracaoMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.moderacao.dto.ModeracaoDTO;
import com.chamaaqui.api.model.moderacao.enums.AlvoModeracaoEnum;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.service.moderacao.ModeracaoService;
import com.chamaaqui.api.service.prestador.PrestadorService;
import com.chamaaqui.api.service.usuario.UsuarioService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ModerarPrestadorUseCase implements IUseCase<ModeracaoDTO, Void> {

    private final ModeracaoService moderacaoService;
    private final PrestadorService prestadorService;
    private final UsuarioService usuarioService;
    private final ModeracaoMapper moderacaoMapper;

    @Override
    @Transactional
    public Void execute(ModeracaoDTO dados) {
        boolean remover = moderacaoService.indicaRemocao(dados.acao());
        PrestadorModel prestador = prestadorService.buscarPorId(dados.alvoId());

        prestadorService.alterarRemocao(prestador, remover);

        moderacaoService.registrar(moderacaoMapper.paraModel(dados, AlvoModeracaoEnum.PRESTADOR,
                usuarioService.buscarReferencia(dados.administradorId())));
        return null;
    }
}
