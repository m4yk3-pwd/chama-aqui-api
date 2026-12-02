package com.chamaaqui.api.model.contatoprestador;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.tipocontato.TipoContatoModel;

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
@Table(name = "TB_CONTATO_PRESTADOR")
@Getter
@Setter
@NoArgsConstructor
public class ContatoPrestadorModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "PK_CONTATO_PRESTADOR")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "FK_PRESTADOR", nullable = false)
    private PrestadorModel prestador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "FK_TIPO_CONTATO", nullable = false)
    private TipoContatoModel tipo;

    @Column(name = "VALOR", nullable = false)
    private String valor;

    @Column(name = "PRINCIPAL", nullable = false)
    private Boolean principal = false;

    @CreationTimestamp
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
