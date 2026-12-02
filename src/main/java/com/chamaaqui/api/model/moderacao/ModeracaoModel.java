package com.chamaaqui.api.model.moderacao;

import java.time.LocalDateTime;
import java.util.UUID;

import com.chamaaqui.api.model.moderacao.enums.AcaoModeracaoEnum;
import com.chamaaqui.api.model.moderacao.enums.AlvoModeracaoEnum;
import org.hibernate.annotations.CreationTimestamp;

import com.chamaaqui.api.model.usuario.UsuarioModel;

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
@Table(name = "TB_MODERACAO")
@Getter
@Setter
@NoArgsConstructor
public class ModeracaoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "PK_MODERACAO")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "FK_USUARIO", nullable = false)
    private UsuarioModel usuario;

    @Enumerated(EnumType.STRING)
    @Column(name = "ALVO", nullable = false, length = 20)
    private AlvoModeracaoEnum alvo;

    @Column(name = "ALVO_ID", nullable = false)
    private UUID alvoId;

    @Enumerated(EnumType.STRING)
    @Column(name = "ACAO", nullable = false, length = 20)
    private AcaoModeracaoEnum acao;

    @Column(name = "MOTIVO")
    private String motivo;

    @CreationTimestamp
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
