package com.chamaaqui.api.model.usuarioperfil;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.chamaaqui.api.model.perfil.PerfilModel;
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
@Table(name = "RL_USUARIO_PERFIL")
@Getter
@Setter
@NoArgsConstructor
public class UsuarioPerfilModel {

    @EmbeddedId
    private UsuarioPerfilId id = new UsuarioPerfilId();

    @MapsId("usuarioId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "FK_USUARIO")
    private UsuarioModel usuario;

    @MapsId("perfilId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "FK_PERFIL")
    private PerfilModel perfil;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "FK_USUARIO_CONCEDENTE")
    private UsuarioModel usuarioConcedente;

    @CreationTimestamp
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
