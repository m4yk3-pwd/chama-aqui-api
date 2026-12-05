package com.chamaaqui.api.application.categoria;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.categoria.mapper.CategoriaMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.categoria.dto.CategoriaRequestDTO;
import com.chamaaqui.api.model.categoria.dto.CategoriaResponseDTO;
import com.chamaaqui.api.service.categoria.CategoriaService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CadastrarCategoriaUseCase implements IUseCase<CategoriaRequestDTO, CategoriaResponseDTO> {

    private final CategoriaService categoriaService;
    private final CategoriaMapper categoriaMapper;

    @Override
    @Transactional
    public CategoriaResponseDTO execute(CategoriaRequestDTO dados) {
        categoriaService.validarNomeDisponivel(dados.nome(), null);
        CategoriaModel categoria = categoriaService.salvar(categoriaMapper.paraModel(dados));
        return categoriaMapper.paraResponse(categoria);
    }
}
