package com.chamaaqui.api.model.usuarioacao;

import java.time.LocalDateTime;

import com.chamaaqui.api.model.usuarioacao.enums.EfeitoPermissaoEnum;
import org.hibernate.annotations.CreationTimestamp;

import com.chamaaqui.api.model.acao.AcaoModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "RL_USUARIO_ACAO")
@Getter
@Setter
@NoArgsConstructor
public class UsuarioAcaoModel {

    @EmbeddedId
    private UsuarioAcaoId id = new UsuarioAcaoId();

    @MapsId("usuarioId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "FK_USUARIO")
    private UsuarioModel usuario;

    @MapsId("acaoId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "FK_ACAO")
    private AcaoModel acao;

    @Enumerated(EnumType.STRING)
    @Column(name = "EFEITO", nullable = false, length = 20)
    private EfeitoPermissaoEnum efeito;

    @Column(name = "MOTIVO")
    private String motivo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "FK_USUARIO_CONCEDENTE")
    private UsuarioModel usuarioConcedente;

    @Column(name = "EXPIRA_EM")
    private LocalDateTime expiraEm;

    @CreationTimestamp
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
