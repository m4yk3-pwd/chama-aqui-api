package com.chamaaqui.api.model.fotoprestador;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import com.chamaaqui.api.model.prestador.PrestadorModel;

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
@Table(name = "TB_FOTO_PRESTADOR")
@Getter
@Setter
@NoArgsConstructor
public class FotoPrestadorModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "PK_FOTO_PRESTADOR")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "FK_PRESTADOR", nullable = false)
    private PrestadorModel prestador;

    @Column(name = "URL", nullable = false)
    private String url;

    @Column(name = "TEXTO_ALTERNATIVO")
    private String textoAlternativo;

    @Column(name = "ORDEM", nullable = false)
    private Short ordem = 0;

    @CreationTimestamp
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
