package com.chamaaqui.api.application.localizacao;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chamaaqui.api.application.localizacao.mapper.LocalizacaoMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.localizacao.EstadoModel;
import com.chamaaqui.api.model.localizacao.dto.CidadeResponseDTO;
import com.chamaaqui.api.model.localizacao.dto.FiltroCidadesDTO;
import com.chamaaqui.api.service.localizacao.LocalizacaoService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ListarCidadesPorEstadoUseCase implements IUseCase<FiltroCidadesDTO, Page<CidadeResponseDTO>> {

    private final LocalizacaoService localizacaoService;
    private final LocalizacaoMapper localizacaoMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<CidadeResponseDTO> execute(FiltroCidadesDTO filtro) {
        EstadoModel estado = localizacaoService.buscarEstadoPorSigla(filtro.siglaEstado());
        return localizacaoService.listarCidades(estado, filtro.nome(), filtro.pageable())
                .map(localizacaoMapper::paraCidadeResponse);
    }
}
