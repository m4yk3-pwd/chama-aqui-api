package com.chamaaqui.api.service.favorito;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.chamaaqui.api.model.favorito.FavoritoId;
import com.chamaaqui.api.model.favorito.FavoritoModel;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;
import com.chamaaqui.api.repository.favorito.FavoritoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FavoritoService {

    private static final Sort MAIS_RECENTES_PRIMEIRO = Sort.by(Sort.Direction.DESC, "createdAt");

    private final FavoritoRepository favoritoRepository;

    public void adicionar(FavoritoModel favorito) {
        if (!favoritoRepository.existsById(favorito.getId())) {
            favoritoRepository.save(favorito);
        }
    }

    public void remover(UUID usuarioId, UUID prestadorId) {
        favoritoRepository.deleteById(new FavoritoId(usuarioId, prestadorId));
    }

    public List<UUID> listarIdsDosPrestadores(UUID usuarioId) {
        return favoritoRepository.buscarIdsDosPrestadoresDoUsuario(usuarioId);
    }

    public Page<FavoritoModel> listarDoUsuario(UUID usuarioId, Pageable pageable) {
        return favoritoRepository.buscarVisiveisDoUsuario(usuarioId, StatusContaEnum.ATIVA,
                PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), MAIS_RECENTES_PRIMEIRO));
    }
}
