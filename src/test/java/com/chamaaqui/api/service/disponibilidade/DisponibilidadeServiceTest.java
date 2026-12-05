package com.chamaaqui.api.service.disponibilidade;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.disponibilidade.DisponibilidadeModel;
import com.chamaaqui.api.model.disponibilidade.enums.DiaSemanaEnum;

class DisponibilidadeServiceTest {

    private final DisponibilidadeService disponibilidadeService = new DisponibilidadeService();

    @Test
    void deveAceitarFaixasSemSobreposicaoIncluindoFaixasEncostadas() {
        List<DisponibilidadeModel> disponibilidades = List.of(
                disponibilidade(DiaSemanaEnum.SEGUNDA, "13:00", "18:00"),
                disponibilidade(DiaSemanaEnum.SEGUNDA, "08:00", "13:00"),
                disponibilidade(DiaSemanaEnum.TERCA, "08:00", "18:00"));

        assertThatCode(() -> disponibilidadeService.validar(disponibilidades)).doesNotThrowAnyException();
        assertThatCode(() -> disponibilidadeService.validar(List.of())).doesNotThrowAnyException();
    }

    @Test
    void deveRecusarFimIgualOuAntesDoInicio() {
        assertThatThrownBy(() -> disponibilidadeService.validar(
                List.of(disponibilidade(DiaSemanaEnum.SABADO, "12:00", "12:00"))))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("A hora de fim deve ser depois da hora de início (SABADO).");
        assertThatThrownBy(() -> disponibilidadeService.validar(
                List.of(disponibilidade(DiaSemanaEnum.SABADO, "18:00", "08:00"))))
                .isInstanceOf(ValidacaoException.class);
    }

    @Test
    void deveRecusarFaixasSobrepostasNoMesmoDia() {
        assertThatThrownBy(() -> disponibilidadeService.validar(List.of(
                disponibilidade(DiaSemanaEnum.QUARTA, "14:00", "18:00"),
                disponibilidade(DiaSemanaEnum.QUARTA, "08:00", "14:30"))))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("Os horários de QUARTA se sobrepõem.");
    }

    private DisponibilidadeModel disponibilidade(DiaSemanaEnum dia, String inicio, String fim) {
        DisponibilidadeModel disponibilidade = new DisponibilidadeModel();
        disponibilidade.setDia(dia);
        disponibilidade.setHoraInicio(LocalTime.parse(inicio));
        disponibilidade.setHoraFim(LocalTime.parse(fim));
        return disponibilidade;
    }
}
