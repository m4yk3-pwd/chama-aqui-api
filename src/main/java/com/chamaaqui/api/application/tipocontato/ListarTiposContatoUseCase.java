package com.chamaaqui.api.application.tipocontato;

import java.util.List;

import org.springframework.stereotype.Component;

import com.chamaaqui.api.application.tipocontato.mapper.TipoContatoMapper;
import com.chamaaqui.api.common.usecase.IUseCase;
import com.chamaaqui.api.model.tipocontato.dto.TipoContatoResponseDTO;
import com.chamaaqui.api.service.tipocontato.TipoContatoService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ListarTiposContatoUseCase implements IUseCase<Void, List<TipoContatoResponseDTO>> {

    private final TipoContatoService tipoContatoService;
    private final TipoContatoMapper tipoContatoMapper;

    @Override
    public List<TipoContatoResponseDTO> execute(Void entrada) {
        return tipoContatoService.listarAtivos().stream()
                .map(tipoContatoMapper::paraResponse)
                .toList();
    }
}
