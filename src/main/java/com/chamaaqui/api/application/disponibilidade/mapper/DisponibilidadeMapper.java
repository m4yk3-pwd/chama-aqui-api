package com.chamaaqui.api.application.disponibilidade.mapper;

import org.springframework.stereotype.Component;

import com.chamaaqui.api.model.disponibilidade.DisponibilidadeModel;
import com.chamaaqui.api.model.disponibilidade.dto.DisponibilidadeRequestDTO;
import com.chamaaqui.api.model.disponibilidade.dto.DisponibilidadeResponseDTO;
import com.chamaaqui.api.model.prestador.PrestadorModel;

@Component
public class DisponibilidadeMapper {

    public DisponibilidadeResponseDTO paraResponse(DisponibilidadeModel disponibilidade) {
        return new DisponibilidadeResponseDTO(
                disponibilidade.getDia(),
                disponibilidade.getHoraInicio(),
                disponibilidade.getHoraFim());
    }

    public DisponibilidadeModel paraModel(DisponibilidadeRequestDTO dados, PrestadorModel prestador) {
        DisponibilidadeModel disponibilidade = new DisponibilidadeModel();
        disponibilidade.setPrestador(prestador);
        disponibilidade.setDia(dados.dia());
        disponibilidade.setHoraInicio(dados.horaInicio());
        disponibilidade.setHoraFim(dados.horaFim());
        return disponibilidade;
    }
}
