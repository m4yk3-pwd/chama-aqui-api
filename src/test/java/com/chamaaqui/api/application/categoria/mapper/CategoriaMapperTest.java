package com.chamaaqui.api.application.categoria.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.categoria.dto.CategoriaRequestDTO;
import com.chamaaqui.api.model.categoria.dto.CategoriaResponseDTO;

class CategoriaMapperTest {

    private final CategoriaMapper categoriaMapper = new CategoriaMapper();

    @Test
    void deveConverterModelParaResponse() {
        CategoriaModel categoria = new CategoriaModel();
        categoria.setId(UUID.randomUUID());
        categoria.setNome("Jardinagem");
        categoria.setSlug("jardinagem");
        categoria.setDescricao("Poda e paisagismo.");
        categoria.setIcone("planta");

        CategoriaResponseDTO resposta = categoriaMapper.paraResponse(categoria);

        assertThat(resposta).isEqualTo(new CategoriaResponseDTO(
                categoria.getId(), "Jardinagem", "jardinagem", "Poda e paisagismo.", "planta", true));
    }

    @Test
    void deveCriarModelLimpandoTextos() {
        CategoriaModel categoria = categoriaMapper.paraModel(new CategoriaRequestDTO(" Jardinagem ", "  ", " planta "));

        assertThat(categoria.getId()).isNull();
        assertThat(categoria.getNome()).isEqualTo("Jardinagem");
        assertThat(categoria.getDescricao()).isNull();
        assertThat(categoria.getIcone()).isEqualTo("planta");
        assertThat(categoria.getAtiva()).isTrue();
    }

    @Test
    void deveAtualizarModelExistenteSemTrocarId() {
        CategoriaModel categoria = new CategoriaModel();
        UUID id = UUID.randomUUID();
        categoria.setId(id);
        categoria.setIcone("antigo");

        categoriaMapper.atualizarModel(categoria, new CategoriaRequestDTO("Limpeza", "Faxina", null));

        assertThat(categoria.getId()).isEqualTo(id);
        assertThat(categoria.getNome()).isEqualTo("Limpeza");
        assertThat(categoria.getDescricao()).isEqualTo("Faxina");
        assertThat(categoria.getIcone()).isNull();
    }
}
