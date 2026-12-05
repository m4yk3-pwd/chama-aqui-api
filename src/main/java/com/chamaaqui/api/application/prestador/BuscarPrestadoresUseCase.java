package com.chamaaqui.api.application.prestador;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.prestador.mapper.PrestadorMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.prestador.dto.BuscaPrestadoresDTO;
import com.chamaaqui.api.model.prestador.dto.PrestadorResumoDTO;
import com.chamaaqui.api.model.prestador.enums.OrdenacaoBuscaPrestadorEnum;
import com.chamaaqui.api.service.prestador.PrestadorService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class BuscarPrestadoresUseCase implements IUseCase<BuscaPrestadoresDTO, Page<PrestadorResumoDTO>> {

    private final PrestadorService prestadorService;
    private final PrestadorMapper prestadorMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<PrestadorResumoDTO> execute(BuscaPrestadoresDTO busca) {
        OrdenacaoBuscaPrestadorEnum ordenacao = prestadorService.definirOrdenacaoBusca(busca.filtro());
        return prestadorService.buscar(busca.filtro(), ordenacao, busca.pageable())
                .map(prestadorMapper::paraResumo);
    }
}
