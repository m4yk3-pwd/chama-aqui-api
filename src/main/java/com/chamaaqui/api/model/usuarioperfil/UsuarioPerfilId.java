package com.chamaaqui.api.model.usuarioperfil;

import java.io.Serializable;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class UsuarioPerfilId implements Serializable {

    @Column(name = "FK_USUARIO")
    private UUID usuarioId;

    @Column(name = "FK_PERFIL")
    private UUID perfilId;
}
