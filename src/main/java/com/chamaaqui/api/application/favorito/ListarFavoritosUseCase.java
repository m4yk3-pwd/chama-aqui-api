package com.chamaaqui.api.application.favorito;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.favorito.mapper.FavoritoMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.favorito.dto.FavoritoResponseDTO;
import com.chamaaqui.api.model.favorito.dto.ListagemFavoritosDTO;
import com.chamaaqui.api.service.favorito.FavoritoService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ListarFavoritosUseCase implements IUseCase<ListagemFavoritosDTO, Page<FavoritoResponseDTO>> {

    private final FavoritoService favoritoService;
    private final FavoritoMapper favoritoMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<FavoritoResponseDTO> execute(ListagemFavoritosDTO listagem) {
        return favoritoService.listarDoUsuario(listagem.usuarioId(), listagem.pageable())
                .map(favoritoMapper::paraResponse);
    }
}
