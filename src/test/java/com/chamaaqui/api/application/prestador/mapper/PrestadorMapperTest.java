package com.chamaaqui.api.application.prestador.mapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.chamaaqui.api.model.disponibilidade.enums.DiaSemanaEnum;
import com.chamaaqui.api.model.disponibilidade.dto.DisponibilidadeResponseDTO;
import com.chamaaqui.api.model.disponibilidade.DisponibilidadeModel;
import com.chamaaqui.api.application.disponibilidade.mapper.DisponibilidadeMapper;
import com.chamaaqui.api.application.categoria.mapper.CategoriaMapper;
import com.chamaaqui.api.application.contatoprestador.mapper.ContatoPrestadorMapper;
import com.chamaaqui.api.application.fotoprestador.mapper.FotoPrestadorMapper;
import com.chamaaqui.api.application.localizacao.mapper.LocalizacaoMapper;
import com.chamaaqui.api.application.servico.mapper.ServicoMapper;
import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.contatoprestador.ContatoPrestadorModel;
import com.chamaaqui.api.model.fotoprestador.FotoPrestadorModel;
import com.chamaaqui.api.model.localizacao.CidadeModel;
import com.chamaaqui.api.model.localizacao.EstadoModel;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.prestador.dto.PerfilPrestadorRequestDTO;
import com.chamaaqui.api.model.prestador.dto.PerfilPrestadorResponseDTO;
import com.chamaaqui.api.model.prestador.dto.PrestadorEncontradoDTO;
import com.chamaaqui.api.model.prestador.dto.PrestadorResumoDTO;
import com.chamaaqui.api.model.servico.ServicoModel;
import com.chamaaqui.api.model.tipocontato.TipoContatoModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;

class PrestadorMapperTest {

    private static final String FOTO_USUARIO = "https://imagens.chamaaqui.com.br/usuarios/joao.jpg";

    private final PrestadorMapper prestadorMapper = new PrestadorMapper(new LocalizacaoMapper(), new CategoriaMapper(),
            new ContatoPrestadorMapper(), new ServicoMapper(), new FotoPrestadorMapper(), new DisponibilidadeMapper());

    private PrestadorModel prestador;
    private CidadeModel ouroPreto;

    @BeforeEach
    void setUp() {
        EstadoModel minas = new EstadoModel();
        minas.setSigla("MG");
        ouroPreto = cidade("Ouro Preto", minas);

        UsuarioModel usuario = new UsuarioModel();
        usuario.setFotoUrl(FOTO_USUARIO);
        prestador = new PrestadorModel();
        prestador.setId(UUID.randomUUID());
        prestador.setUsuario(usuario);
        prestador.setNomeProfissional("João Eletricista");
        prestador.setCidade(ouroPreto);
        prestador.setLatitude(new BigDecimal("-20.385700"));
        prestador.setLongitude(new BigDecimal("-43.503500"));
        prestador.getCategorias().addAll(Set.of(categoria("Tecnologia"), categoria("Casa e manutenção")));
        prestador.getRegioesAtuacao().addAll(Set.of(ouroPreto, cidade("Mariana", minas)));
        prestador.getContatos().addAll(List.of(contato("EMAIL", "joao@email.com", false),
                contato("WHATSAPP", "31999998888", true)));
        prestador.getServicos().addAll(List.of(servico("Pintura", true), servico("Instalação", true),
                servico("Inativo", false)));
        FotoPrestadorModel foto = new FotoPrestadorModel();
        foto.setUrl("https://imagens.chamaaqui.com.br/prestadores/quadro.jpg");
        prestador.getFotos().add(foto);
        prestador.getDisponibilidades().addAll(List.of(
                disponibilidade(DiaSemanaEnum.SABADO, "08:00", "12:00"),
                disponibilidade(DiaSemanaEnum.SEGUNDA, "14:00", "18:00"),
                disponibilidade(DiaSemanaEnum.SEGUNDA, "08:00", "12:00")));
    }

    @Test
    void perfilDoProprioPrestadorDeveIncluirCoordenadasEListasOrdenadas() {
        PerfilPrestadorResponseDTO perfil = prestadorMapper.paraPerfilDoProprioPrestador(prestador);

        assertThat(perfil.fotoUrl()).isEqualTo(FOTO_USUARIO);
        assertThat(perfil.latitude()).isEqualByComparingTo("-20.3857");
        assertThat(perfil.cidade().uf()).isEqualTo("MG");
        assertThat(perfil.categorias()).extracting("nome").containsExactly("Casa e manutenção", "Tecnologia");
        assertThat(perfil.regioesAtuacao()).extracting("nome").containsExactly("Mariana", "Ouro Preto");
        assertThat(perfil.contatos()).extracting("tipo").containsExactly("WHATSAPP", "EMAIL");
        assertThat(perfil.servicos()).extracting("titulo").containsExactly("Instalação", "Pintura");
        assertThat(perfil.fotos()).hasSize(1);
        assertThat(perfil.disponibilidades())
                .extracting(DisponibilidadeResponseDTO::dia, DisponibilidadeResponseDTO::horaInicio)
                .containsExactly(
                        tuple(DiaSemanaEnum.SEGUNDA, LocalTime.of(8, 0)),
                        tuple(DiaSemanaEnum.SEGUNDA, LocalTime.of(14, 0)),
                        tuple(DiaSemanaEnum.SABADO, LocalTime.of(8, 0)));
    }

    @Test
    void perfilPublicoDeveOcultarCoordenadas() {
        PerfilPrestadorResponseDTO perfil = prestadorMapper.paraPerfilPublico(prestador);

        assertThat(perfil.latitude()).isNull();
        assertThat(perfil.longitude()).isNull();
        assertThat(perfil.contatos().getFirst().link()).isEqualTo("https://wa.me/5531999998888");
    }

    @Test
    void resumoDeveArredondarDistanciaEOrdenarCategorias() {
        PrestadorResumoDTO resumo = prestadorMapper.paraResumo(
                new PrestadorEncontradoDTO(prestador, new BigDecimal("80.00"), 3.24567));

        assertThat(resumo.id()).isEqualTo(prestador.getId());
        assertThat(resumo.fotoUrl()).isEqualTo(FOTO_USUARIO);
        assertThat(resumo.categorias()).containsExactly("Casa e manutenção", "Tecnologia");
        assertThat(resumo.menorPreco()).isEqualByComparingTo("80");
        assertThat(resumo.distanciaKm()).isEqualByComparingTo("3.2");
        assertThat(prestadorMapper.paraResumo(new PrestadorEncontradoDTO(prestador, null, null)).distanciaKm()).isNull();
    }

    @Test
    void resumoDoModelDeveUsarMenorPrecoDosServicosAtivosESemDistancia() {
        prestador.getServicos().get(0).setPrecoAPartirDe(new BigDecimal("120.00"));
        prestador.getServicos().get(1).setPrecoAPartirDe(new BigDecimal("80.00"));
        prestador.getServicos().get(2).setPrecoAPartirDe(new BigDecimal("10.00"));

        PrestadorResumoDTO resumo = prestadorMapper.paraResumo(prestador);

        assertThat(resumo.menorPreco()).isEqualByComparingTo("80");
        assertThat(resumo.distanciaKm()).isNull();
        assertThat(resumo.categorias()).containsExactly("Casa e manutenção", "Tecnologia");
    }

    @Test
    void deveAtualizarDadosBasicosLimpandoTextos() {
        PrestadorModel novo = new PrestadorModel();
        PerfilPrestadorRequestDTO dados = new PerfilPrestadorRequestDTO(" João ", "  ", (short) 10, ouroPreto.getId(),
                new BigDecimal("-20.3857"), new BigDecimal("-43.5035"), new BigDecimal("15"),
                Set.of(), Set.of(), List.of(), List.of(), null);

        prestadorMapper.atualizarModel(novo, dados, ouroPreto);

        assertThat(novo.getNomeProfissional()).isEqualTo("João");
        assertThat(novo.getDescricao()).isNull();
        assertThat(novo.getAnosExperiencia()).isEqualTo((short) 10);
        assertThat(novo.getCidade()).isSameAs(ouroPreto);
        assertThat(novo.getLatitude()).isEqualByComparingTo("-20.3857");
        assertThat(novo.getRaioAtendimentoKm()).isEqualByComparingTo("15");
    }

    private CidadeModel cidade(String nome, EstadoModel estado) {
        CidadeModel cidade = new CidadeModel();
        cidade.setId(UUID.randomUUID());
        cidade.setNome(nome);
        cidade.setEstado(estado);
        return cidade;
    }

    private CategoriaModel categoria(String nome) {
        CategoriaModel categoria = new CategoriaModel();
        categoria.setId(UUID.randomUUID());
        categoria.setNome(nome);
        return categoria;
    }

    private ContatoPrestadorModel contato(String codigo, String valor, boolean principal) {
        TipoContatoModel tipo = new TipoContatoModel();
        tipo.setCodigo(codigo);
        ContatoPrestadorModel contato = new ContatoPrestadorModel();
        contato.setTipo(tipo);
        contato.setValor(valor);
        contato.setPrincipal(principal);
        return contato;
    }

    private ServicoModel servico(String titulo, boolean ativo) {
        ServicoModel servico = new ServicoModel();
        servico.setTitulo(titulo);
        servico.setAtivo(ativo);
        servico.setCategoria(categoria("Casa e manutenção"));
        return servico;
    }

    private DisponibilidadeModel disponibilidade(DiaSemanaEnum dia, String inicio, String fim) {
        DisponibilidadeModel disponibilidade = new DisponibilidadeModel();
        disponibilidade.setDia(dia);
        disponibilidade.setHoraInicio(LocalTime.parse(inicio));
        disponibilidade.setHoraFim(LocalTime.parse(fim));
        return disponibilidade;
    }
}
