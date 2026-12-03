package com.chamaaqui.api.application.tipocontato.mapper;

import org.springframework.stereotype.Component;

import com.chamaaqui.api.model.tipocontato.TipoContatoModel;
import com.chamaaqui.api.model.tipocontato.dto.TipoContatoResponseDTO;

@Component
public class TipoContatoMapper {

    public TipoContatoResponseDTO paraResponse(TipoContatoModel tipo) {
        return new TipoContatoResponseDTO(tipo.getCodigo(), tipo.getNome(), tipo.getIcone());
    }
}
