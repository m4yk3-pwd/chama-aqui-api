package com.chamaaqui.api.application.categoria;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.chamaaqui.api.application.categoria.mapper.CategoriaMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.categoria.dto.CategoriaResponseDTO;
import com.chamaaqui.api.service.categoria.CategoriaService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ListarCategoriasAtivasUseCase implements IUseCase<Pageable, Page<CategoriaResponseDTO>> {

    private final CategoriaService categoriaService;
    private final CategoriaMapper categoriaMapper;

    @Override
    public Page<CategoriaResponseDTO> execute(Pageable pageable) {
        return categoriaService.listarAtivas(pageable).map(categoriaMapper::paraResponse);
    }
}
