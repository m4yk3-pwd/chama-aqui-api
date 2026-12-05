package com.chamaaqui.api.application.categoria;

import org.springframework.stereotype.Component;

import com.chamaaqui.api.application.categoria.mapper.CategoriaMapper;
import com.chamaaqui.api.common.usecase.RecuperarUseCase;
import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.categoria.dto.CategoriaResponseDTO;
import com.chamaaqui.api.repository.categoria.CategoriaRepository;

@Component
public class BuscarCategoriaUseCase extends RecuperarUseCase<CategoriaModel, CategoriaResponseDTO> {

    private final CategoriaMapper categoriaMapper;

    public BuscarCategoriaUseCase(CategoriaRepository categoriaRepository, CategoriaMapper categoriaMapper) {
        super(categoriaRepository);
        this.categoriaMapper = categoriaMapper;
    }

    @Override
    protected CategoriaResponseDTO toResponse(CategoriaModel categoria) {
        return categoriaMapper.paraResponse(categoria);
    }
}
