package com.chamaaqui.api.application.localizacao;

import java.util.List;

import org.springframework.stereotype.Component;

import com.chamaaqui.api.application.localizacao.mapper.LocalizacaoMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.localizacao.dto.EstadoResponseDTO;
import com.chamaaqui.api.service.localizacao.LocalizacaoService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ListarEstadosUseCase implements IUseCase<Void, List<EstadoResponseDTO>> {

    private final LocalizacaoService localizacaoService;
    private final LocalizacaoMapper localizacaoMapper;

    @Override
    public List<EstadoResponseDTO> execute(Void entrada) {
        return localizacaoService.listarEstados().stream()
                .map(localizacaoMapper::paraEstadoResponse)
                .toList();
    }
}
