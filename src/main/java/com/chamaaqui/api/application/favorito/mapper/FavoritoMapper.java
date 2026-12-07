package com.chamaaqui.api.application.favorito.mapper;

import org.springframework.stereotype.Component;

import com.chamaaqui.api.application.prestador.mapper.PrestadorMapper;
import com.chamaaqui.api.model.favorito.FavoritoId;
import com.chamaaqui.api.model.favorito.FavoritoModel;
import com.chamaaqui.api.model.favorito.dto.FavoritoResponseDTO;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class FavoritoMapper {

    private final PrestadorMapper prestadorMapper;

    public FavoritoResponseDTO paraResponse(FavoritoModel favorito) {
        return new FavoritoResponseDTO(prestadorMapper.paraResumo(favorito.getPrestador()), favorito.getCreatedAt());
    }

    public FavoritoModel paraModel(UsuarioModel usuario, PrestadorModel prestador) {
        FavoritoModel favorito = new FavoritoModel();
        favorito.setId(new FavoritoId(usuario.getId(), prestador.getId()));
        favorito.setUsuario(usuario);
        favorito.setPrestador(prestador);
        return favorito;
    }
}
