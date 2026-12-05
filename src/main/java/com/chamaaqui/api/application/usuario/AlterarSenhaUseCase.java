package com.chamaaqui.api.application.usuario;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.model.usuario.dto.AlteracaoSenhaDTO;
import com.chamaaqui.api.service.usuario.UsuarioService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AlterarSenhaUseCase implements IUseCase<AlteracaoSenhaDTO, Void> {

    private final UsuarioService usuarioService;

    @Override
    @Transactional
    public Void execute(AlteracaoSenhaDTO alteracao) {
        UsuarioModel usuario = usuarioService.buscarPorId(alteracao.usuarioId());
        usuarioService.alterarSenha(usuario, alteracao.dados().senhaAtual(), alteracao.dados().novaSenha());
        return null;
    }
}
