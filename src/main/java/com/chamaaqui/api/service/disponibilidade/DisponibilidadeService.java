package com.chamaaqui.api.service.disponibilidade;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.disponibilidade.DisponibilidadeModel;

@Service
public class DisponibilidadeService {

    private static final Comparator<DisponibilidadeModel> POR_DIA_E_INICIO = Comparator
            .comparing(DisponibilidadeModel::getDia)
            .thenComparing(DisponibilidadeModel::getHoraInicio);

    public void validar(List<DisponibilidadeModel> disponibilidades) {
        disponibilidades.forEach(this::validarHorario);

        List<DisponibilidadeModel> ordenadas = disponibilidades.stream().sorted(POR_DIA_E_INICIO).toList();
        for (int i = 1; i < ordenadas.size(); i++) {
            DisponibilidadeModel anterior = ordenadas.get(i - 1);
            DisponibilidadeModel atual = ordenadas.get(i);
            if (anterior.getDia() == atual.getDia() && atual.getHoraInicio().isBefore(anterior.getHoraFim())) {
                throw new ValidacaoException("Os horários de " + atual.getDia() + " se sobrepõem.");
            }
        }
    }

    private void validarHorario(DisponibilidadeModel disponibilidade) {
        if (!disponibilidade.getHoraFim().isAfter(disponibilidade.getHoraInicio())) {
            throw new ValidacaoException("A hora de fim deve ser depois da hora de início ("
                    + disponibilidade.getDia() + ").");
        }
    }
}
