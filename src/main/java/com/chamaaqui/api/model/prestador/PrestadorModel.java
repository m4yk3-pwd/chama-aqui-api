package com.chamaaqui.api.model.prestador;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.chamaaqui.api.model.disponibilidade.DisponibilidadeModel;
import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.contatoprestador.ContatoPrestadorModel;
import com.chamaaqui.api.model.fotoprestador.FotoPrestadorModel;
import com.chamaaqui.api.model.localizacao.CidadeModel;
import com.chamaaqui.api.model.servico.ServicoModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "TB_PRESTADOR")
@Getter
@Setter
@NoArgsConstructor
public class PrestadorModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "PK_PRESTADOR")
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "FK_USUARIO", nullable = false, unique = true)
    private UsuarioModel usuario;

    @Column(name = "NOME_PROFISSIONAL", nullable = false)
    private String nomeProfissional;

    @Column(name = "DESCRICAO")
    private String descricao;

    @Column(name = "ANOS_EXPERIENCIA")
    private Short anosExperiencia;

    @Column(name = "LATITUDE", precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(name = "LONGITUDE", precision = 9, scale = 6)
    private BigDecimal longitude;

    @Column(name = "RAIO_ATENDIMENTO_KM", precision = 5, scale = 1)
    private BigDecimal raioAtendimentoKm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "FK_CIDADE")
    private CidadeModel cidade;

    @Column(name = "NOTA_MEDIA", nullable = false, precision = 2, scale = 1)
    private BigDecimal notaMedia = BigDecimal.ZERO;

    @Column(name = "TOTAL_AVALIACOES", nullable = false)
    private Integer totalAvaliacoes = 0;

    @Column(name = "EM_DESTAQUE", nullable = false)
    private Boolean emDestaque = false;

    @Column(name = "PERFIL_REMOVIDO", nullable = false)
    private Boolean perfilRemovido = false;

    @ManyToMany
    @JoinTable(
            name = "RL_PRESTADOR_CATEGORIA",
            joinColumns = @JoinColumn(name = "FK_PRESTADOR"),
            inverseJoinColumns = @JoinColumn(name = "FK_CATEGORIA"))
    private Set<CategoriaModel> categorias = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "RL_REGIAO_ATUACAO",
            joinColumns = @JoinColumn(name = "FK_PRESTADOR"),
            inverseJoinColumns = @JoinColumn(name = "FK_CIDADE"))
    private Set<CidadeModel> regioesAtuacao = new HashSet<>();

    @OneToMany(mappedBy = "prestador", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ServicoModel> servicos = new ArrayList<>();

    @OneToMany(mappedBy = "prestador", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ContatoPrestadorModel> contatos = new ArrayList<>();

    @OneToMany(mappedBy = "prestador", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DisponibilidadeModel> disponibilidades = new ArrayList<>();

    @OneToMany(mappedBy = "prestador", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordem ASC, createdAt ASC")
    private List<FotoPrestadorModel> fotos = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "UPDATED_AT", nullable = false)
    private LocalDateTime updatedAt;
}
