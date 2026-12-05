package com.chamaaqui.api.application.usuario;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.usuario.mapper.UsuarioMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.model.usuario.dto.AtualizacaoUsuarioDTO;
import com.chamaaqui.api.model.usuario.dto.UsuarioResponseDTO;
import com.chamaaqui.api.service.usuario.UsuarioService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AtualizarUsuarioUseCase implements IUseCase<AtualizacaoUsuarioDTO, UsuarioResponseDTO> {

    private final UsuarioService usuarioService;
    private final UsuarioMapper usuarioMapper;

    @Override
    @Transactional
    public UsuarioResponseDTO execute(AtualizacaoUsuarioDTO atualizacao) {
        UsuarioModel usuario = usuarioService.buscarPorId(atualizacao.usuarioId());
        usuarioService.validarEmailDisponivel(atualizacao.dados().email(), usuario.getId());

        usuarioMapper.atualizarModel(usuario, atualizacao.dados());
        return usuarioMapper.paraResponse(usuarioService.salvarDados(usuario));
    }
}
