package com.chamaaqui.api.application.servico.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.servico.ServicoModel;
import com.chamaaqui.api.model.servico.dto.ServicoRequestDTO;
import com.chamaaqui.api.model.servico.dto.ServicoResponseDTO;

class ServicoMapperTest {

    private final ServicoMapper servicoMapper = new ServicoMapper();

    @Test
    void deveCriarModelLimpandoTextos() {
        PrestadorModel prestador = new PrestadorModel();
        CategoriaModel casa = categoria();

        ServicoModel servico = servicoMapper.paraModel(new ServicoRequestDTO(casa.getId(), " Instalação de chuveiro ", " ",
                new BigDecimal("80.00"), " por visita "), prestador, casa);

        assertThat(servico.getPrestador()).isSameAs(prestador);
        assertThat(servico.getCategoria()).isSameAs(casa);
        assertThat(servico.getTitulo()).isEqualTo("Instalação de chuveiro");
        assertThat(servico.getDescricao()).isNull();
        assertThat(servico.getPrecoAPartirDe()).isEqualByComparingTo("80");
        assertThat(servico.getUnidadePreco()).isEqualTo("por visita");
        assertThat(servico.getAtivo()).isTrue();
    }

    @Test
    void deveConverterModelParaResponseComDadosDaCategoria() {
        CategoriaModel casa = categoria();
        ServicoModel servico = new ServicoModel();
        servico.setId(UUID.randomUUID());
        servico.setCategoria(casa);
        servico.setTitulo("Instalação de chuveiro");
        servico.setPrecoAPartirDe(new BigDecimal("80.00"));

        ServicoResponseDTO resposta = servicoMapper.paraResponse(servico);

        assertThat(resposta).isEqualTo(new ServicoResponseDTO(servico.getId(), casa.getId(), "Casa e manutenção",
                "Instalação de chuveiro", null, new BigDecimal("80.00"), null));
    }

    private CategoriaModel categoria() {
        CategoriaModel categoria = new CategoriaModel();
        categoria.setId(UUID.randomUUID());
        categoria.setNome("Casa e manutenção");
        return categoria;
    }
}
