package com.chamaaqui.api.application.auth;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.usuario.mapper.UsuarioMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.perfil.PerfilModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.model.usuario.dto.CadastroUsuarioRequestDTO;
import com.chamaaqui.api.model.usuario.dto.UsuarioCadastradoResponseDTO;
import com.chamaaqui.api.service.perfil.PerfilService;
import com.chamaaqui.api.service.usuario.UsuarioService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CadastrarUsuarioUseCase implements IUseCase<CadastroUsuarioRequestDTO, UsuarioCadastradoResponseDTO> {

    private final UsuarioService usuarioService;
    private final PerfilService perfilService;
    private final UsuarioMapper usuarioMapper;

    @Override
    @Transactional
    public UsuarioCadastradoResponseDTO execute(CadastroUsuarioRequestDTO dados) {
        usuarioService.validarEmailDisponivel(dados.email());
        PerfilModel perfil = perfilService.buscarAutoatribuivelPorCodigo(dados.tipoPerfil().name());
        UsuarioModel usuario = usuarioService.criar(usuarioMapper.paraModel(dados), dados.senha(), perfil);

        return usuarioMapper.paraCadastradoResponse(usuario, perfil);
    }
}
