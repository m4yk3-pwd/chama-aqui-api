package com.chamaaqui.api.application.categoria.mapper;

import static com.chamaaqui.api.common.mapper.MapperUtils.textoOpcional;

import org.springframework.stereotype.Component;

import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.categoria.dto.CategoriaRequestDTO;
import com.chamaaqui.api.model.categoria.dto.CategoriaResponseDTO;

@Component
public class CategoriaMapper {

    public CategoriaResponseDTO paraResponse(CategoriaModel categoria) {
        return new CategoriaResponseDTO(
                categoria.getId(),
                categoria.getNome(),
                categoria.getSlug(),
                categoria.getDescricao(),
                categoria.getIcone(),
                categoria.getAtiva());
    }

    public CategoriaModel paraModel(CategoriaRequestDTO dados) {
        CategoriaModel categoria = new CategoriaModel();
        atualizarModel(categoria, dados);
        return categoria;
    }

    public void atualizarModel(CategoriaModel categoria, CategoriaRequestDTO dados) {
        categoria.setNome(dados.nome().trim());
        categoria.setDescricao(textoOpcional(dados.descricao()));
        categoria.setIcone(textoOpcional(dados.icone()));
    }
}
