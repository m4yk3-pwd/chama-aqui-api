package com.chamaaqui.api.model.categoria;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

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
@Table(name = "TB_CATEGORIA")
@Getter
@Setter
@NoArgsConstructor
public class CategoriaModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "PK_CATEGORIA")
    private UUID id;

    @Column(name = "NOME", nullable = false, unique = true)
    private String nome;

    @Column(name = "SLUG", nullable = false, unique = true)
    private String slug;

    @Column(name = "DESCRICAO")
    private String descricao;

    @Column(name = "ICONE")
    private String icone;

    @Column(name = "ATIVA", nullable = false)
    private Boolean ativa = true;

    @CreationTimestamp
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "UPDATED_AT", nullable = false)
    private LocalDateTime updatedAt;
}
