package com.chamaaqui.api.application.usuario;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.usuario.mapper.UsuarioMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.perfil.PerfilModel;
import com.chamaaqui.api.model.usuario.dto.AdministradorInicialDTO;
import com.chamaaqui.api.service.perfil.PerfilService;
import com.chamaaqui.api.service.usuario.UsuarioService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CriarAdministradorInicialUseCase implements IUseCase<AdministradorInicialDTO, Boolean> {

    private final UsuarioService usuarioService;
    private final PerfilService perfilService;
    private final UsuarioMapper usuarioMapper;

    @Override
    @Transactional
    public Boolean execute(AdministradorInicialDTO dados) {
        if (usuarioService.existePorEmail(dados.email())) {
            return false;
        }

        PerfilModel perfilAdministrador = perfilService.buscarPorCodigo(PerfilService.CODIGO_ADMINISTRADOR);
        usuarioService.criar(usuarioMapper.paraModel(dados), dados.senha(), perfilAdministrador);
        return true;
    }
}
