package com.chamaaqui.api.model.favorito;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "RL_FAVORITO")
@Getter
@Setter
@NoArgsConstructor
public class FavoritoModel {

    @EmbeddedId
    private FavoritoId id = new FavoritoId();

    @MapsId("usuarioId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "FK_USUARIO")
    private UsuarioModel usuario;

    @MapsId("prestadorId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "FK_PRESTADOR")
    private PrestadorModel prestador;

    @CreationTimestamp
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
