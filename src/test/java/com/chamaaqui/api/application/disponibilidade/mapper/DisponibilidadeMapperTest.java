package com.chamaaqui.api.application.disponibilidade.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalTime;

import org.junit.jupiter.api.Test;

import com.chamaaqui.api.model.disponibilidade.DisponibilidadeModel;
import com.chamaaqui.api.model.disponibilidade.dto.DisponibilidadeRequestDTO;
import com.chamaaqui.api.model.disponibilidade.dto.DisponibilidadeResponseDTO;
import com.chamaaqui.api.model.disponibilidade.enums.DiaSemanaEnum;
import com.chamaaqui.api.model.prestador.PrestadorModel;

class DisponibilidadeMapperTest {

    private final DisponibilidadeMapper disponibilidadeMapper = new DisponibilidadeMapper();

    @Test
    void deveConverterIdaEVolta() {
        PrestadorModel prestador = new PrestadorModel();

        DisponibilidadeModel disponibilidade = disponibilidadeMapper.paraModel(
                new DisponibilidadeRequestDTO(DiaSemanaEnum.SEXTA, LocalTime.of(8, 0), LocalTime.of(17, 30)), prestador);
        DisponibilidadeResponseDTO resposta = disponibilidadeMapper.paraResponse(disponibilidade);

        assertThat(disponibilidade.getPrestador()).isSameAs(prestador);
        assertThat(resposta.dia()).isEqualTo(DiaSemanaEnum.SEXTA);
        assertThat(resposta.horaInicio()).isEqualTo(LocalTime.of(8, 0));
        assertThat(resposta.horaFim()).isEqualTo(LocalTime.of(17, 30));
    }
}
