package com.chamaaqui.api.service.favorito;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.chamaaqui.api.model.favorito.FavoritoId;
import com.chamaaqui.api.model.favorito.FavoritoModel;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;
import com.chamaaqui.api.repository.favorito.FavoritoRepository;

class FavoritoServiceTest {

    private final FavoritoRepository favoritoRepository = mock(FavoritoRepository.class);
    private final FavoritoService favoritoService = new FavoritoService(favoritoRepository);
    private final UUID usuarioId = UUID.randomUUID();
    private final UUID prestadorId = UUID.randomUUID();

    @Test
    void deveSalvarFavoritoNovo() {
        FavoritoModel favorito = favorito();
        when(favoritoRepository.existsById(favorito.getId())).thenReturn(false);

        favoritoService.adicionar(favorito);

        verify(favoritoRepository).save(favorito);
    }

    @Test
    void naoDeveDuplicarFavoritoExistente() {
        FavoritoModel favorito = favorito();
        when(favoritoRepository.existsById(favorito.getId())).thenReturn(true);

        favoritoService.adicionar(favorito);

        verify(favoritoRepository, never()).save(any());
    }

    @Test
    void deveRemoverPelaChaveComposta() {
        favoritoService.remover(usuarioId, prestadorId);

        verify(favoritoRepository).deleteById(new FavoritoId(usuarioId, prestadorId));
    }

    @Test
    void deveListarIdsDosPrestadoresFavoritados() {
        when(favoritoRepository.buscarIdsDosPrestadoresDoUsuario(usuarioId)).thenReturn(List.of(prestadorId));

        assertThat(favoritoService.listarIdsDosPrestadores(usuarioId)).containsExactly(prestadorId);
    }

    @Test
    void deveListarSoPrestadoresVisiveisDoMaisRecenteParaOMaisAntigo() {
        favoritoService.listarDoUsuario(usuarioId, PageRequest.of(2, 10, Sort.by("prestador.nomeProfissional")));

        verify(favoritoRepository).buscarVisiveisDoUsuario(usuarioId, StatusContaEnum.ATIVA,
                PageRequest.of(2, 10, Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    private FavoritoModel favorito() {
        FavoritoModel favorito = new FavoritoModel();
        favorito.setId(new FavoritoId(usuarioId, prestadorId));
        return favorito;
    }
}
