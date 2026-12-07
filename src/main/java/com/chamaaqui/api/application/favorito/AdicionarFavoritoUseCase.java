package com.chamaaqui.api.application.favorito;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.favorito.mapper.FavoritoMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.favorito.dto.FavoritoDTO;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.service.favorito.FavoritoService;
import com.chamaaqui.api.service.prestador.PrestadorService;
import com.chamaaqui.api.service.usuario.UsuarioService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AdicionarFavoritoUseCase implements IUseCase<FavoritoDTO, Void> {

    private final PrestadorService prestadorService;
    private final UsuarioService usuarioService;
    private final FavoritoService favoritoService;
    private final FavoritoMapper favoritoMapper;

    @Override
    @Transactional
    public Void execute(FavoritoDTO favorito) {
        PrestadorModel prestador = prestadorService.buscarPublico(favorito.prestadorId());
        UsuarioModel usuario = usuarioService.buscarReferencia(favorito.usuarioId());

        favoritoService.adicionar(favoritoMapper.paraModel(usuario, prestador));
        return null;
    }
}
