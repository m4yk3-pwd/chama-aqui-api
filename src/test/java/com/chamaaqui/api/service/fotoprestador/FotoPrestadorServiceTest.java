package com.chamaaqui.api.service.fotoprestador;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.fotoprestador.FotoPrestadorModel;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.repository.fotoprestador.FotoPrestadorRepository;

class FotoPrestadorServiceTest {

    private FotoPrestadorService fotoPrestadorService;
    private PrestadorModel prestador;

    @BeforeEach
    void setUp() {
        FotoPrestadorRepository fotoPrestadorRepository = mock(FotoPrestadorRepository.class);
        when(fotoPrestadorRepository.save(any(FotoPrestadorModel.class))).thenAnswer(invocacao -> {
            FotoPrestadorModel foto = invocacao.getArgument(0);
            foto.setId(UUID.randomUUID());
            return foto;
        });
        fotoPrestadorService = new FotoPrestadorService(fotoPrestadorRepository);
        prestador = new PrestadorModel();
    }

    @Test
    void deveAdicionarFotoNoFimDaGaleria() {
        FotoPrestadorModel primeira = fotoPrestadorService.adicionar(prestador, new FotoPrestadorModel());
        FotoPrestadorModel segunda = fotoPrestadorService.adicionar(prestador, new FotoPrestadorModel());

        assertThat(primeira.getId()).isNotNull();
        assertThat(primeira.getOrdem()).isEqualTo((short) 0);
        assertThat(segunda.getOrdem()).isEqualTo((short) 1);
        assertThat(prestador.getFotos()).containsExactly(primeira, segunda);
    }

    @Test
    void deveContinuarOrdemDepoisDeUmaRemocao() {
        FotoPrestadorModel primeira = fotoPrestadorService.adicionar(prestador, new FotoPrestadorModel());
        fotoPrestadorService.adicionar(prestador, new FotoPrestadorModel());
        fotoPrestadorService.remover(prestador, primeira);

        FotoPrestadorModel terceira = fotoPrestadorService.adicionar(prestador, new FotoPrestadorModel());

        assertThat(terceira.getOrdem()).isEqualTo((short) 2);
        assertThat(prestador.getFotos()).hasSize(2).doesNotContain(primeira);
    }

    @Test
    void deveRejeitarFotoAlemDoLimite() {
        for (int i = 0; i < FotoPrestadorService.MAXIMO_FOTOS; i++) {
            fotoPrestadorService.adicionar(prestador, new FotoPrestadorModel());
        }

        assertThatThrownBy(() -> fotoPrestadorService.validarNovaFoto(prestador, null))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("O perfil pode ter no máximo 10 fotos.");
    }

    @Test
    void deveRejeitarTextoAlternativoLongoDemais() {
        fotoPrestadorService.validarNovaFoto(prestador, "a".repeat(255));

        assertThatThrownBy(() -> fotoPrestadorService.validarNovaFoto(prestador, "a".repeat(256)))
                .isInstanceOf(ValidacaoException.class);
    }

    @Test
    void deveBuscarSomenteFotosDoProprioPrestador() {
        FotoPrestadorModel foto = fotoPrestadorService.adicionar(prestador, new FotoPrestadorModel());

        assertThat(fotoPrestadorService.buscarDoPrestador(prestador, foto.getId())).isSameAs(foto);
        assertThatThrownBy(() -> fotoPrestadorService.buscarDoPrestador(prestador, UUID.randomUUID()))
                .isInstanceOf(EntidadeNaoEncontradaException.class);
    }
}
