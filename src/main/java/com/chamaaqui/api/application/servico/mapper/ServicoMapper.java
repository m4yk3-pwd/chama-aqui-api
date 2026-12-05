package com.chamaaqui.api.application.servico.mapper;

import static com.chamaaqui.api.common.mapper.MapperUtils.textoOpcional;

import org.springframework.stereotype.Component;

import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.servico.ServicoModel;
import com.chamaaqui.api.model.servico.dto.ServicoRequestDTO;
import com.chamaaqui.api.model.servico.dto.ServicoResponseDTO;

@Component
public class ServicoMapper {

    public ServicoResponseDTO paraResponse(ServicoModel servico) {
        return new ServicoResponseDTO(
                servico.getId(),
                servico.getCategoria().getId(),
                servico.getCategoria().getNome(),
                servico.getTitulo(),
                servico.getDescricao(),
                servico.getPrecoAPartirDe(),
                servico.getUnidadePreco());
    }

    public ServicoModel paraModel(ServicoRequestDTO dados, PrestadorModel prestador, CategoriaModel categoria) {
        ServicoModel servico = new ServicoModel();
        servico.setPrestador(prestador);
        servico.setCategoria(categoria);
        servico.setTitulo(dados.titulo().trim());
        servico.setDescricao(textoOpcional(dados.descricao()));
        servico.setPrecoAPartirDe(dados.precoAPartirDe());
        servico.setUnidadePreco(textoOpcional(dados.unidadePreco()));
        return servico;
    }
}
