package com.chamaaqui.api.application.favorito.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.chamaaqui.api.application.disponibilidade.mapper.DisponibilidadeMapper;
import com.chamaaqui.api.application.categoria.mapper.CategoriaMapper;
import com.chamaaqui.api.application.contatoprestador.mapper.ContatoPrestadorMapper;
import com.chamaaqui.api.application.fotoprestador.mapper.FotoPrestadorMapper;
import com.chamaaqui.api.application.localizacao.mapper.LocalizacaoMapper;
import com.chamaaqui.api.application.prestador.mapper.PrestadorMapper;
import com.chamaaqui.api.application.servico.mapper.ServicoMapper;
import com.chamaaqui.api.model.favorito.FavoritoModel;
import com.chamaaqui.api.model.favorito.dto.FavoritoResponseDTO;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;

class FavoritoMapperTest {

    private final FavoritoMapper favoritoMapper = new FavoritoMapper(new PrestadorMapper(new LocalizacaoMapper(),
            new CategoriaMapper(), new ContatoPrestadorMapper(), new ServicoMapper(), new FotoPrestadorMapper(), new DisponibilidadeMapper()));

    @Test
    void deveCriarFavoritoComChaveCompostaDoClienteEDoPrestador() {
        UsuarioModel cliente = new UsuarioModel();
        cliente.setId(UUID.randomUUID());
        PrestadorModel prestador = prestador();

        FavoritoModel favorito = favoritoMapper.paraModel(cliente, prestador);

        assertThat(favorito.getUsuario()).isSameAs(cliente);
        assertThat(favorito.getPrestador()).isSameAs(prestador);
        assertThat(favorito.getId().getUsuarioId()).isEqualTo(cliente.getId());
        assertThat(favorito.getId().getPrestadorId()).isEqualTo(prestador.getId());
    }

    @Test
    void deveConverterParaResponseComResumoDoPrestadorEData() {
        FavoritoModel favorito = new FavoritoModel();
        favorito.setPrestador(prestador());
        favorito.setCreatedAt(LocalDateTime.of(2026, 12, 2, 10, 30));

        FavoritoResponseDTO resposta = favoritoMapper.paraResponse(favorito);

        assertThat(resposta.prestador().id()).isEqualTo(favorito.getPrestador().getId());
        assertThat(resposta.prestador().distanciaKm()).isNull();
        assertThat(resposta.favoritadoEm()).isEqualTo(LocalDateTime.of(2026, 12, 2, 10, 30));
    }

    private PrestadorModel prestador() {
        PrestadorModel prestador = new PrestadorModel();
        prestador.setId(UUID.randomUUID());
        prestador.setUsuario(new UsuarioModel());
        prestador.setNomeProfissional("João Eletricista");
        return prestador;
    }
}
