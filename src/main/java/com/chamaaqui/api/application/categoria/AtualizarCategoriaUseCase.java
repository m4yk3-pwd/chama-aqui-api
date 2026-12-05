package com.chamaaqui.api.application.categoria;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.categoria.mapper.CategoriaMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.categoria.dto.AtualizacaoCategoriaDTO;
import com.chamaaqui.api.model.categoria.dto.CategoriaResponseDTO;
import com.chamaaqui.api.service.categoria.CategoriaService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AtualizarCategoriaUseCase implements IUseCase<AtualizacaoCategoriaDTO, CategoriaResponseDTO> {

    private final CategoriaService categoriaService;
    private final CategoriaMapper categoriaMapper;

    @Override
    @Transactional
    public CategoriaResponseDTO execute(AtualizacaoCategoriaDTO atualizacao) {
        CategoriaModel categoria = categoriaService.buscarPorId(atualizacao.id());
        categoriaService.validarNomeDisponivel(atualizacao.dados().nome(), categoria.getId());

        categoriaMapper.atualizarModel(categoria, atualizacao.dados());
        return categoriaMapper.paraResponse(categoriaService.salvar(categoria));
    }
}
