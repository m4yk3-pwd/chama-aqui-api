package com.chamaaqui.api.model.localizacao;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "TB_CIDADE")
@Getter
@Setter
@NoArgsConstructor
public class CidadeModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "PK_CIDADE")
    private UUID id;

    @Column(name = "CODIGO_IBGE", nullable = false, unique = true)
    private Integer codigoIbge;

    @Column(name = "NOME", nullable = false)
    private String nome;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "FK_ESTADO", nullable = false)
    private EstadoModel estado;
}
