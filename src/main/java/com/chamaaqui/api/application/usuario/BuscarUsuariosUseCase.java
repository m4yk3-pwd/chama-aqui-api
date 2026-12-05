package com.chamaaqui.api.application.usuario;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.usuario.mapper.UsuarioMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.usuario.dto.BuscaUsuariosDTO;
import com.chamaaqui.api.model.usuario.dto.UsuarioResponseDTO;
import com.chamaaqui.api.service.usuario.UsuarioService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class BuscarUsuariosUseCase implements IUseCase<BuscaUsuariosDTO, Page<UsuarioResponseDTO>> {

    private final UsuarioService usuarioService;
    private final UsuarioMapper usuarioMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<UsuarioResponseDTO> execute(BuscaUsuariosDTO busca) {
        return usuarioService.buscar(busca.filtro(), busca.pageable()).map(usuarioMapper::paraResponse);
    }
}
