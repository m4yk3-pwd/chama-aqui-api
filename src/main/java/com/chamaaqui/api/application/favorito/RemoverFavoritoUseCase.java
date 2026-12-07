package com.chamaaqui.api.application.favorito;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.favorito.dto.FavoritoDTO;
import com.chamaaqui.api.service.favorito.FavoritoService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RemoverFavoritoUseCase implements IUseCase<FavoritoDTO, Void> {

    private final FavoritoService favoritoService;

    @Override
    @Transactional
    public Void execute(FavoritoDTO favorito) {
        favoritoService.remover(favorito.usuarioId(), favorito.prestadorId());
        return null;
    }
}
