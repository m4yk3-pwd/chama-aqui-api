package com.chamaaqui.api.application.localizacao.mapper;

import org.springframework.stereotype.Component;

import com.chamaaqui.api.model.localizacao.CidadeModel;
import com.chamaaqui.api.model.localizacao.EstadoModel;
import com.chamaaqui.api.model.localizacao.dto.CidadeResponseDTO;
import com.chamaaqui.api.model.localizacao.dto.EstadoResponseDTO;

@Component
public class LocalizacaoMapper {

    public EstadoResponseDTO paraEstadoResponse(EstadoModel estado) {
        return new EstadoResponseDTO(estado.getId(), estado.getCodigoIbge(), estado.getSigla(), estado.getNome());
    }

    public CidadeResponseDTO paraCidadeResponse(CidadeModel cidade) {
        if (cidade == null) {
            return null;
        }
        return new CidadeResponseDTO(
                cidade.getId(),
                cidade.getCodigoIbge(),
                cidade.getNome(),
                cidade.getEstado().getSigla());
    }
}
