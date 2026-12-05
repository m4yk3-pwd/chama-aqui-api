package com.chamaaqui.api.application.usuario;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.moderacao.mapper.ModeracaoMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.moderacao.dto.ModeracaoDTO;
import com.chamaaqui.api.model.moderacao.enums.AcaoModeracaoEnum;
import com.chamaaqui.api.model.moderacao.enums.AlvoModeracaoEnum;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.model.usuario.dto.AlteracaoStatusUsuarioDTO;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;
import com.chamaaqui.api.service.moderacao.ModeracaoService;
import com.chamaaqui.api.service.usuario.UsuarioService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AlterarStatusUsuarioUseCase implements IUseCase<AlteracaoStatusUsuarioDTO, Void> {

    private final UsuarioService usuarioService;
    private final ModeracaoService moderacaoService;
    private final ModeracaoMapper moderacaoMapper;

    @Override
    @Transactional
    public Void execute(AlteracaoStatusUsuarioDTO alteracao) {
        UsuarioModel usuario = usuarioService.buscarPorId(alteracao.usuarioId());
        usuarioService.alterarStatus(usuario, alteracao.novoStatus(), alteracao.administradorId());

        AcaoModeracaoEnum acao = alteracao.novoStatus() == StatusContaEnum.SUSPENSA
                ? AcaoModeracaoEnum.SUSPENDER
                : AcaoModeracaoEnum.REATIVAR;
        ModeracaoDTO moderacao = new ModeracaoDTO(alteracao.administradorId(), usuario.getId(), acao, null);
        moderacaoService.registrar(moderacaoMapper.paraModel(moderacao, AlvoModeracaoEnum.USUARIO,
                usuarioService.buscarReferencia(alteracao.administradorId())));
        return null;
    }
}
