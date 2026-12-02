package com.chamaaqui.api.model.disponibilidade;

import java.time.LocalTime;
import java.util.UUID;

import com.chamaaqui.api.model.disponibilidade.enums.DiaSemanaEnum;

import com.chamaaqui.api.model.prestador.PrestadorModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "TB_DISPONIBILIDADE")
@Getter
@Setter
@NoArgsConstructor
public class DisponibilidadeModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "PK_DISPONIBILIDADE")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "FK_PRESTADOR", nullable = false)
    private PrestadorModel prestador;

    @Enumerated(EnumType.STRING)
    @Column(name = "DIA", nullable = false, length = 20)
    private DiaSemanaEnum dia;

    @Column(name = "HORA_INICIO", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "HORA_FIM", nullable = false)
    private LocalTime horaFim;
}
