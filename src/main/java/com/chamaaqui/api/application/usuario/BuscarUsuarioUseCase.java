package com.chamaaqui.api.application.usuario;

import org.springframework.stereotype.Component;

import com.chamaaqui.api.application.usuario.mapper.UsuarioMapper;
import com.chamaaqui.api.common.usecase.RecuperarUseCase;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.model.usuario.dto.UsuarioResponseDTO;
import com.chamaaqui.api.repository.usuario.UsuarioRepository;

@Component
public class BuscarUsuarioUseCase extends RecuperarUseCase<UsuarioModel, UsuarioResponseDTO> {

    private final UsuarioMapper usuarioMapper;

    public BuscarUsuarioUseCase(UsuarioRepository usuarioRepository, UsuarioMapper usuarioMapper) {
        super(usuarioRepository);
        this.usuarioMapper = usuarioMapper;
    }

    @Override
    protected UsuarioResponseDTO toResponse(UsuarioModel usuario) {
        return usuarioMapper.paraResponse(usuario);
    }
}
