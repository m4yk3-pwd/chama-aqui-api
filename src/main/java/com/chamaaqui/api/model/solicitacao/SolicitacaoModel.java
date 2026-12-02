package com.chamaaqui.api.model.solicitacao;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.servico.ServicoModel;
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
@Table(name = "TB_SOLICITACAO")
@Getter
@Setter
@NoArgsConstructor
public class SolicitacaoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "PK_SOLICITACAO")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "FK_USUARIO", nullable = false)
    private UsuarioModel usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "FK_PRESTADOR", nullable = false)
    private PrestadorModel prestador;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "FK_SERVICO")
    private ServicoModel servico;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "FK_CATEGORIA")
    private CategoriaModel categoria;

    @Column(name = "DESCRICAO", nullable = false)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 20)
    private StatusSolicitacaoEnum status = StatusSolicitacaoEnum.SOLICITADA;

    @Column(name = "CONCLUIDA_EM")
    private LocalDateTime concluidaEm;

    @Column(name = "CANCELADA_EM")
    private LocalDateTime canceladaEm;

    @Column(name = "MOTIVO_CANCELAMENTO")
    private String motivoCancelamento;

    @CreationTimestamp
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "UPDATED_AT", nullable = false)
    private LocalDateTime updatedAt;
}
