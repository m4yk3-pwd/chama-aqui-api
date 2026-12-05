package com.chamaaqui.api.repository.prestador;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.chamaaqui.api.model.disponibilidade.enums.DiaSemanaEnum;
import com.chamaaqui.api.model.disponibilidade.DisponibilidadeModel;
import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.contatoprestador.ContatoPrestadorModel;
import com.chamaaqui.api.model.localizacao.CidadeModel;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.prestador.dto.FiltroBuscaPrestadorDTO;
import com.chamaaqui.api.model.prestador.dto.PrestadorEncontradoDTO;
import com.chamaaqui.api.model.prestador.enums.OrdenacaoBuscaPrestadorEnum;
import com.chamaaqui.api.model.servico.ServicoModel;
import com.chamaaqui.api.model.tipocontato.TipoContatoModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PrestadorBuscaRepositoryTest {

    private static final BigDecimal LATITUDE_OURO_PRETO = new BigDecimal("-20.385700");
    private static final BigDecimal LONGITUDE_OURO_PRETO = new BigDecimal("-43.503500");
    private static final Pageable PRIMEIRA_PAGINA = PageRequest.of(0, 20);

    @Autowired
    private PrestadorRepository prestadorRepository;

    @Autowired
    private TestEntityManager entityManager;

    private CategoriaModel casa;
    private CategoriaModel tecnologia;
    private CidadeModel ouroPreto;
    private CidadeModel mariana;

    @BeforeEach
    void setUp() {
        entityManager.getEntityManager().createNativeQuery("TRUNCATE TABLE TB_PRESTADOR CASCADE").executeUpdate();

        casa = categoria("casa-e-manutencao");
        tecnologia = categoria("tecnologia");
        CategoriaModel limpeza = categoria("limpeza");
        ouroPreto = cidade(3146107);
        mariana = cidade(3140001);
        CidadeModel beloHorizonte = cidade(3106200);

        PrestadorModel ana = prestador("Ana Eletricista", casa, ouroPreto, "-20.385700", "-43.503500", "4.8", "Instalação de chuveiro", "80.00");
        PrestadorModel bruno = prestador("Bruno Técnico", tecnologia, mariana, "-20.377700", "-43.416100", "4.0", "Formatação de computador", "120.00");
        prestador("Carla Faxina", limpeza, beloHorizonte, "-19.916700", "-43.934500", "5.0", "Faxina completa", null);

        disponibilidade(ana, DiaSemanaEnum.SEGUNDA, "08:00", "18:00");
        disponibilidade(ana, DiaSemanaEnum.SABADO, "08:00", "12:00");
        disponibilidade(bruno, DiaSemanaEnum.SEGUNDA, "19:00", "22:00");

        PrestadorModel removido = prestador("Daniel Removido", casa, ouroPreto, null, null, "4.9", "Pintura", "50.00");
        removido.setPerfilRemovido(true);
        disponibilidade(removido, DiaSemanaEnum.SABADO, "08:00", "12:00");
        PrestadorModel suspenso = prestador("Eva Suspensa", casa, ouroPreto, null, null, "4.9", "Reparos", "50.00");
        suspenso.getUsuario().setStatus(StatusContaEnum.SUSPENSA);
        PrestadorModel semContato = prestador("Fabio Incompleto", casa, ouroPreto, null, null, "4.9", "Elétrica", "50.00");
        semContato.getContatos().clear();

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void deveRetornarSoPerfisCompletosDeContasAtivasOrdenadosPorAvaliacao() {
        assertThat(nomes(buscar(filtro().build(), OrdenacaoBuscaPrestadorEnum.AVALIACAO)))
                .containsExactly("Carla Faxina", "Ana Eletricista", "Bruno Técnico");
    }

    @Test
    void deveBuscarTermoNoNomeNoServicoENaCategoria() {
        assertThat(nomes(buscar(filtro().termo("ELETRIC").build(), OrdenacaoBuscaPrestadorEnum.NOME)))
                .containsExactly("Ana Eletricista");
        assertThat(nomes(buscar(filtro().termo("chuveiro").build(), OrdenacaoBuscaPrestadorEnum.NOME)))
                .containsExactly("Ana Eletricista");
        assertThat(nomes(buscar(filtro().termo("limpeza").build(), OrdenacaoBuscaPrestadorEnum.NOME)))
                .containsExactly("Carla Faxina");
        assertThat(nomes(buscar(filtro().termo("100%").build(), OrdenacaoBuscaPrestadorEnum.NOME)))
                .isEmpty();
    }

    @Test
    void deveFiltrarPorCategoriaCidadeNotaEPreco() {
        assertThat(nomes(buscar(filtro().categoriaId(casa.getId()).build(), OrdenacaoBuscaPrestadorEnum.NOME)))
                .containsExactly("Ana Eletricista");
        assertThat(nomes(buscar(filtro().cidadeId(mariana.getId()).build(), OrdenacaoBuscaPrestadorEnum.NOME)))
                .containsExactly("Bruno Técnico");
        assertThat(nomes(buscar(filtro().notaMinima("4.5").build(), OrdenacaoBuscaPrestadorEnum.NOME)))
                .containsExactly("Ana Eletricista", "Carla Faxina");
        assertThat(nomes(buscar(filtro().precoMaximo("100").build(), OrdenacaoBuscaPrestadorEnum.NOME)))
                .containsExactly("Ana Eletricista");
    }

    @Test
    void deveFiltrarPorDiaEHorarioDeAtendimento() {
        assertThat(nomes(buscar(filtro().dia(DiaSemanaEnum.SABADO).build(), OrdenacaoBuscaPrestadorEnum.NOME)))
                .containsExactly("Ana Eletricista");
        assertThat(nomes(buscar(filtro().dia(DiaSemanaEnum.SEGUNDA).build(), OrdenacaoBuscaPrestadorEnum.NOME)))
                .containsExactly("Ana Eletricista", "Bruno Técnico");
        assertThat(nomes(buscar(filtro().dia(DiaSemanaEnum.SEGUNDA).horario("20:00").build(),
                OrdenacaoBuscaPrestadorEnum.NOME)))
                .containsExactly("Bruno Técnico");
        assertThat(nomes(buscar(filtro().dia(DiaSemanaEnum.SEGUNDA).horario("18:00").build(),
                OrdenacaoBuscaPrestadorEnum.NOME)))
                .isEmpty();
        assertThat(nomes(buscar(filtro().horario("10:00").build(), OrdenacaoBuscaPrestadorEnum.NOME)))
                .containsExactly("Ana Eletricista");
        assertThat(nomes(buscar(filtro().dia(DiaSemanaEnum.DOMINGO).build(), OrdenacaoBuscaPrestadorEnum.NOME)))
                .isEmpty();
    }

    @Test
    void deveOrdenarPorMenorPrecoComSemPrecoNoFim() {
        Page<PrestadorEncontradoDTO> pagina = buscar(filtro().build(), OrdenacaoBuscaPrestadorEnum.PRECO);

        assertThat(nomes(pagina)).containsExactly("Ana Eletricista", "Bruno Técnico", "Carla Faxina");
        assertThat(pagina.getContent().getFirst().menorPreco()).isEqualByComparingTo("80");
        assertThat(pagina.getContent().getLast().menorPreco()).isNull();
    }

    @Test
    void deveCalcularDistanciaOrdenarEFiltrarPorRaio() {
        Page<PrestadorEncontradoDTO> todos = buscar(
                filtro().localizacao(LATITUDE_OURO_PRETO, LONGITUDE_OURO_PRETO).build(), OrdenacaoBuscaPrestadorEnum.DISTANCIA);

        assertThat(nomes(todos)).containsExactly("Ana Eletricista", "Bruno Técnico", "Carla Faxina");
        assertThat(todos.getContent().get(0).distanciaKm()).isLessThan(0.1);
        assertThat(todos.getContent().get(1).distanciaKm()).isBetween(8.0, 10.0);
        assertThat(todos.getContent().get(2).distanciaKm()).isBetween(65.0, 75.0);

        Page<PrestadorEncontradoDTO> proximos = buscar(
                filtro().localizacao(LATITUDE_OURO_PRETO, LONGITUDE_OURO_PRETO).distanciaMaximaKm("20").build(),
                OrdenacaoBuscaPrestadorEnum.DISTANCIA);
        assertThat(nomes(proximos)).containsExactly("Ana Eletricista", "Bruno Técnico");
        assertThat(proximos.getTotalElements()).isEqualTo(2);
    }

    @Test
    void naoDeveCalcularDistanciaSemLocalizacaoDoCliente() {
        assertThat(buscar(filtro().build(), OrdenacaoBuscaPrestadorEnum.NOME).getContent())
                .allMatch(encontrado -> encontrado.distanciaKm() == null);
    }

    @Test
    void devePaginarComTotalCorreto() {
        Page<PrestadorEncontradoDTO> pagina = prestadorRepository.buscar(
                filtro().build(), OrdenacaoBuscaPrestadorEnum.NOME, PageRequest.of(1, 2));

        assertThat(nomes(pagina)).containsExactly("Carla Faxina");
        assertThat(pagina.getTotalElements()).isEqualTo(3);
        assertThat(pagina.getTotalPages()).isEqualTo(2);
    }

    private Page<PrestadorEncontradoDTO> buscar(FiltroBuscaPrestadorDTO filtro, OrdenacaoBuscaPrestadorEnum ordenacao) {
        return prestadorRepository.buscar(filtro, ordenacao, PRIMEIRA_PAGINA);
    }

    private List<String> nomes(Page<PrestadorEncontradoDTO> pagina) {
        return pagina.getContent().stream().map(encontrado -> encontrado.prestador().getNomeProfissional()).toList();
    }

    private PrestadorModel prestador(String nome, CategoriaModel categoria, CidadeModel cidade, String latitude,
                                     String longitude, String nota, String tituloServico, String preco) {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setNome(nome);
        usuario.setEmail(UUID.randomUUID() + "@teste.com");
        usuario.setSenhaHash("hash");
        entityManager.persist(usuario);

        PrestadorModel prestador = new PrestadorModel();
        prestador.setUsuario(usuario);
        prestador.setNomeProfissional(nome);
        prestador.setCidade(cidade);
        prestador.setLatitude(latitude == null ? null : new BigDecimal(latitude));
        prestador.setLongitude(longitude == null ? null : new BigDecimal(longitude));
        prestador.setNotaMedia(new BigDecimal(nota));
        prestador.getCategorias().add(categoria);
        prestador.getRegioesAtuacao().add(cidade);

        ServicoModel servico = new ServicoModel();
        servico.setPrestador(prestador);
        servico.setCategoria(categoria);
        servico.setTitulo(tituloServico);
        servico.setPrecoAPartirDe(preco == null ? null : new BigDecimal(preco));
        prestador.getServicos().add(servico);

        ContatoPrestadorModel contato = new ContatoPrestadorModel();
        contato.setPrestador(prestador);
        contato.setTipo(entityManager.getEntityManager()
                .createQuery("select t from TipoContatoModel t where t.codigo = 'WHATSAPP'", TipoContatoModel.class)
                .getSingleResult());
        contato.setValor("31999998888");
        contato.setPrincipal(true);
        prestador.getContatos().add(contato);

        return entityManager.persist(prestador);
    }

    private void disponibilidade(PrestadorModel prestador, DiaSemanaEnum dia, String inicio, String fim) {
        DisponibilidadeModel disponibilidade = new DisponibilidadeModel();
        disponibilidade.setPrestador(prestador);
        disponibilidade.setDia(dia);
        disponibilidade.setHoraInicio(LocalTime.parse(inicio));
        disponibilidade.setHoraFim(LocalTime.parse(fim));
        prestador.getDisponibilidades().add(disponibilidade);
        entityManager.persist(disponibilidade);
    }

    private CategoriaModel categoria(String slug) {
        return entityManager.getEntityManager()
                .createQuery("select c from CategoriaModel c where c.slug = :slug", CategoriaModel.class)
                .setParameter("slug", slug)
                .getSingleResult();
    }

    private CidadeModel cidade(int codigoIbge) {
        return entityManager.getEntityManager()
                .createQuery("select c from CidadeModel c where c.codigoIbge = :codigo", CidadeModel.class)
                .setParameter("codigo", codigoIbge)
                .getSingleResult();
    }

    private static Filtro filtro() {
        return new Filtro();
    }

    private static final class Filtro {
        private String termo;
        private UUID categoriaId;
        private UUID cidadeId;
        private BigDecimal latitude;
        private BigDecimal longitude;
        private BigDecimal distanciaMaximaKm;
        private BigDecimal notaMinima;
        private BigDecimal precoMaximo;
        private DiaSemanaEnum dia;
        private LocalTime horario;

        Filtro termo(String valor) { termo = valor; return this; }
        Filtro categoriaId(UUID valor) { categoriaId = valor; return this; }
        Filtro cidadeId(UUID valor) { cidadeId = valor; return this; }
        Filtro localizacao(BigDecimal lat, BigDecimal lon) { latitude = lat; longitude = lon; return this; }
        Filtro distanciaMaximaKm(String valor) { distanciaMaximaKm = new BigDecimal(valor); return this; }
        Filtro notaMinima(String valor) { notaMinima = new BigDecimal(valor); return this; }
        Filtro precoMaximo(String valor) { precoMaximo = new BigDecimal(valor); return this; }
        Filtro dia(DiaSemanaEnum valor) { dia = valor; return this; }
        Filtro horario(String valor) { horario = LocalTime.parse(valor); return this; }

        FiltroBuscaPrestadorDTO build() {
            return new FiltroBuscaPrestadorDTO(termo, categoriaId, cidadeId, latitude, longitude,
                    distanciaMaximaKm, notaMinima, precoMaximo, dia, horario, null);
        }
    }
}
