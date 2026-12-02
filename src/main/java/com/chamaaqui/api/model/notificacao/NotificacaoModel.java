package com.chamaaqui.api.model.notificacao;

import java.time.LocalDateTime;
import java.util.UUID;

import com.chamaaqui.api.model.notificacao.enums.CanalNotificacaoEnum;
import com.chamaaqui.api.model.notificacao.enums.StatusNotificacaoEnum;
import org.hibernate.annotations.CreationTimestamp;

import com.chamaaqui.api.model.solicitacao.SolicitacaoModel;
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
@Table(name = "TB_NOTIFICACAO")
@Getter
@Setter
@NoArgsConstructor
public class NotificacaoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "PK_NOTIFICACAO")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "FK_SOLICITACAO")
    private SolicitacaoModel solicitacao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "FK_USUARIO", nullable = false)
    private UsuarioModel usuario;

    @Enumerated(EnumType.STRING)
    @Column(name = "CANAL", nullable = false, length = 20)
    private CanalNotificacaoEnum canal;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 20)
    private StatusNotificacaoEnum status = StatusNotificacaoEnum.PENDENTE;

    @Column(name = "CONTEUDO", nullable = false)
    private String conteudo;

    @Column(name = "ENVIADA_EM")
    private LocalDateTime enviadaEm;

    @Column(name = "LIDA_EM")
    private LocalDateTime lidaEm;

    @CreationTimestamp
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
