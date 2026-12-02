package com.chamaaqui.api.repository.usuario;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.model.usuario.dto.FiltroBuscaUsuarioDTO;

public interface UsuarioBuscaRepository {

    Page<UsuarioModel> buscar(FiltroBuscaUsuarioDTO filtro, Pageable pageable);
}
