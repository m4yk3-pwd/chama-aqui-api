package com.chamaaqui.api.application.favorito;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.service.favorito.FavoritoService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ListarIdsFavoritosUseCase implements IUseCase<UUID, List<UUID>> {

    private final FavoritoService favoritoService;

    @Override
    @Transactional(readOnly = true)
    public List<UUID> execute(UUID usuarioId) {
        return favoritoService.listarIdsDosPrestadores(usuarioId);
    }
}
