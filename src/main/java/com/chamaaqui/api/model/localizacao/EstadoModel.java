package com.chamaaqui.api.model.localizacao;

import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "TB_ESTADO")
@Getter
@Setter
@NoArgsConstructor
public class EstadoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "PK_ESTADO")
    private UUID id;

    @Column(name = "CODIGO_IBGE", nullable = false, unique = true)
    private Short codigoIbge;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "SIGLA", nullable = false, unique = true, length = 2)
    private String sigla;

    @Column(name = "NOME", nullable = false)
    private String nome;
}
