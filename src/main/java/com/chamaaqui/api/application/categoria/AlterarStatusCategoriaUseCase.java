package com.chamaaqui.api.application.categoria;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.categoria.dto.AlteracaoStatusCategoriaDTO;
import com.chamaaqui.api.service.categoria.CategoriaService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AlterarStatusCategoriaUseCase implements IUseCase<AlteracaoStatusCategoriaDTO, Void> {

    private final CategoriaService categoriaService;

    @Override
    @Transactional
    public Void execute(AlteracaoStatusCategoriaDTO alteracao) {
        CategoriaModel categoria = categoriaService.buscarPorId(alteracao.id());
        categoriaService.alterarStatus(categoria, alteracao.ativa());
        return null;
    }
}
