package com.chamaaqui.api.service.servico;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.servico.ServicoModel;
import com.chamaaqui.api.repository.servico.ServicoRepository;

class ServicoServiceTest {

    private final ServicoRepository servicoRepository = mock(ServicoRepository.class);
    private final ServicoService servicoService = new ServicoService(servicoRepository);
    private final PrestadorModel prestador = new PrestadorModel();

    @Test
    void deveEncontrarCategoriaDoServicoEntreAsDoPerfil() {
        CategoriaModel casa = categoria();

        assertThat(servicoService.buscarCategoriaDoPerfil(casa.getId(), "Instalação de chuveiro", Set.of(casa)))
                .isSameAs(casa);
    }

    @Test
    void deveRejeitarServicoDeCategoriaForaDoPerfil() {
        CategoriaModel casa = categoria();
        UUID outraCategoria = UUID.randomUUID();

        assertThatThrownBy(() -> servicoService.buscarCategoriaDoPerfil(outraCategoria, " Formatação ", Set.of(casa)))
                .isInstanceOf(ValidacaoException.class)
                .hasMessageContaining("\"Formatação\"");
    }

    @Test
    void deveBuscarServicoAtivoDoPrestadorOuRejeitar() {
        prestador.setId(UUID.randomUUID());
        ServicoModel servico = new ServicoModel();
        UUID servicoId = UUID.randomUUID();
        UUID deOutroPrestador = UUID.randomUUID();
        when(servicoRepository.findByIdAndPrestadorIdAndAtivoTrue(servicoId, prestador.getId())).thenReturn(Optional.of(servico));
        when(servicoRepository.findByIdAndPrestadorIdAndAtivoTrue(deOutroPrestador, prestador.getId())).thenReturn(Optional.empty());

        assertThat(servicoService.buscarAtivoDoPrestador(servicoId, prestador)).isSameAs(servico);
        assertThatThrownBy(() -> servicoService.buscarAtivoDoPrestador(deOutroPrestador, prestador))
                .isInstanceOf(ValidacaoException.class);
    }

    private CategoriaModel categoria() {
        CategoriaModel categoria = new CategoriaModel();
        categoria.setId(UUID.randomUUID());
        categoria.setNome("Casa e manutenção");
        return categoria;
    }
}
