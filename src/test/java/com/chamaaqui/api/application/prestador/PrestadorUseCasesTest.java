package com.chamaaqui.api.application.prestador;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import com.chamaaqui.api.service.disponibilidade.DisponibilidadeService;
import com.chamaaqui.api.model.disponibilidade.enums.DiaSemanaEnum;
import com.chamaaqui.api.model.disponibilidade.dto.DisponibilidadeRequestDTO;
import com.chamaaqui.api.model.disponibilidade.DisponibilidadeModel;
import com.chamaaqui.api.application.disponibilidade.mapper.DisponibilidadeMapper;
import com.chamaaqui.api.application.categoria.mapper.CategoriaMapper;
import com.chamaaqui.api.application.contatoprestador.mapper.ContatoPrestadorMapper;
import com.chamaaqui.api.application.fotoprestador.mapper.FotoPrestadorMapper;
import com.chamaaqui.api.application.localizacao.mapper.LocalizacaoMapper;
import com.chamaaqui.api.application.prestador.mapper.PrestadorMapper;
import com.chamaaqui.api.application.servico.mapper.ServicoMapper;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.contatoprestador.ContatoPrestadorModel;
import com.chamaaqui.api.model.contatoprestador.dto.ContatoPrestadorRequestDTO;
import com.chamaaqui.api.model.fotoprestador.FotoPrestadorModel;
import com.chamaaqui.api.model.localizacao.CidadeModel;
import com.chamaaqui.api.model.localizacao.EstadoModel;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.prestador.dto.PerfilPrestadorRequestDTO;
import com.chamaaqui.api.model.prestador.dto.PerfilPrestadorResponseDTO;
import com.chamaaqui.api.model.prestador.dto.SalvarPerfilPrestadorDTO;
import com.chamaaqui.api.model.servico.ServicoModel;
import com.chamaaqui.api.model.servico.dto.ServicoRequestDTO;
import com.chamaaqui.api.model.tipocontato.TipoContatoModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.service.categoria.CategoriaService;
import com.chamaaqui.api.service.contatoprestador.ContatoPrestadorService;
import com.chamaaqui.api.service.localizacao.LocalizacaoService;
import com.chamaaqui.api.service.prestador.PrestadorService;
import com.chamaaqui.api.service.servico.ServicoService;
import com.chamaaqui.api.service.tipocontato.TipoContatoService;

class PrestadorUseCasesTest {

    private final UUID usuarioId = UUID.randomUUID();
    private final UUID cidadeId = UUID.randomUUID();
    private final UUID categoriaId = UUID.randomUUID();

    private PrestadorService prestadorService;
    private LocalizacaoService localizacaoService;
    private CategoriaService categoriaService;
    private ContatoPrestadorService contatoPrestadorService;
    private ServicoService servicoService;
    private TipoContatoService tipoContatoService;
    private DisponibilidadeService disponibilidadeService;
    private final PrestadorMapper prestadorMapper = new PrestadorMapper(new LocalizacaoMapper(), new CategoriaMapper(),
            new ContatoPrestadorMapper(), new ServicoMapper(), new FotoPrestadorMapper(), new DisponibilidadeMapper());
    private SalvarPerfilPrestadorUseCase salvarPerfilPrestadorUseCase;

    private PrestadorModel prestador;
    private CidadeModel cidade;
    private PerfilPrestadorRequestDTO dados;

    @BeforeEach
    void setUp() {
        prestadorService = mock(PrestadorService.class);
        localizacaoService = mock(LocalizacaoService.class);
        categoriaService = mock(CategoriaService.class);
        contatoPrestadorService = mock(ContatoPrestadorService.class);
        servicoService = mock(ServicoService.class);
        tipoContatoService = mock(TipoContatoService.class);
        disponibilidadeService = mock(DisponibilidadeService.class);
        salvarPerfilPrestadorUseCase = new SalvarPerfilPrestadorUseCase(prestadorService, localizacaoService,
                categoriaService, tipoContatoService, contatoPrestadorService, servicoService,
                disponibilidadeService, prestadorMapper, new ContatoPrestadorMapper(), new ServicoMapper(), new DisponibilidadeMapper());

        EstadoModel minas = new EstadoModel();
        minas.setSigla("MG");
        cidade = new CidadeModel();
        cidade.setId(cidadeId);
        cidade.setNome("Ouro Preto");
        cidade.setEstado(minas);

        prestador = new PrestadorModel();
        prestador.setId(UUID.randomUUID());
        prestador.setUsuario(new UsuarioModel());
        prestador.setNomeProfissional("João");
        prestador.setCidade(cidade);
        prestador.setLatitude(new BigDecimal("-20.3857"));
        prestador.setLongitude(new BigDecimal("-43.5035"));

        dados = new PerfilPrestadorRequestDTO(" João Eletricista ", " ", (short) 10, cidadeId,
                new BigDecimal("-20.3857"), new BigDecimal("-43.5035"), null,
                Set.of(categoriaId), Set.of(cidadeId),
                List.of(new ContatoPrestadorRequestDTO("WHATSAPP", "31999998888", null)),
                List.of(new ServicoRequestDTO(categoriaId, "Instalação", null, null, null)),
                List.of(new DisponibilidadeRequestDTO(DiaSemanaEnum.SEGUNDA, LocalTime.of(8, 0), LocalTime.of(18, 0))));
    }

    @Test
    @SuppressWarnings("unchecked")
    void salvarDeveValidarMontarESubstituirTudoAntesDeSalvar() {
        Set<CidadeModel> regioes = Set.of(cidade);
        CategoriaModel categoria = new CategoriaModel();
        categoria.setId(categoriaId);
        Set<CategoriaModel> categorias = Set.of(categoria);
        TipoContatoModel whatsapp = contatoWhatsapp().getTipo();
        when(prestadorService.buscarOuCriarDoUsuario(usuarioId)).thenReturn(prestador);
        when(localizacaoService.buscarCidadePorId(cidadeId)).thenReturn(cidade);
        when(localizacaoService.buscarCidadesPorIds(dados.regiaoCidadeIds())).thenReturn(regioes);
        when(categoriaService.buscarAtivasPorIds(dados.categoriaIds())).thenReturn(categorias);
        when(tipoContatoService.buscarAtivoPorCodigo("WHATSAPP")).thenReturn(whatsapp);
        when(servicoService.buscarCategoriaDoPerfil(categoriaId, "Instalação", categorias)).thenReturn(categoria);
        when(prestadorService.salvar(prestador)).thenReturn(prestador);

        PerfilPrestadorResponseDTO resposta = salvarPerfilPrestadorUseCase.execute(new SalvarPerfilPrestadorDTO(usuarioId, dados));

        assertThat(resposta.id()).isEqualTo(prestador.getId());
        assertThat(resposta.latitude()).isEqualByComparingTo("-20.3857");
        assertThat(prestador.getNomeProfissional()).isEqualTo("João Eletricista");
        assertThat(prestador.getDescricao()).isNull();
        assertThat(prestador.getAnosExperiencia()).isEqualTo((short) 10);

        ArgumentCaptor<List<ContatoPrestadorModel>> contatos = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<List<ServicoModel>> servicos = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<List<DisponibilidadeModel>> disponibilidades = ArgumentCaptor.forClass(List.class);
        InOrder ordem = inOrder(prestadorService, contatoPrestadorService, disponibilidadeService);
        ordem.verify(prestadorService).validarCoordenadas(dados.latitude(), dados.longitude());
        ordem.verify(prestadorService).buscarOuCriarDoUsuario(usuarioId);
        ordem.verify(contatoPrestadorService).validarENormalizar(any());
        ordem.verify(disponibilidadeService).validar(any());
        ordem.verify(prestadorService).substituirCategoriasERegioes(prestador, categorias, regioes);
        ordem.verify(prestadorService).substituirContatosEServicos(eq(prestador), contatos.capture(), servicos.capture());
        ordem.verify(prestadorService).substituirDisponibilidades(eq(prestador), disponibilidades.capture());
        ordem.verify(prestadorService).salvar(prestador);
        assertThat(contatos.getValue()).singleElement()
                .satisfies(contato -> assertThat(contato.getTipo()).isSameAs(whatsapp));
        assertThat(servicos.getValue()).singleElement()
                .satisfies(servico -> assertThat(servico.getCategoria()).isSameAs(categoria));
        assertThat(disponibilidades.getValue()).singleElement().satisfies(disponibilidade -> {
            assertThat(disponibilidade.getPrestador()).isSameAs(prestador);
            assertThat(disponibilidade.getDia()).isEqualTo(DiaSemanaEnum.SEGUNDA);
            assertThat(disponibilidade.getHoraFim()).isEqualTo(LocalTime.of(18, 0));
        });
    }

    @Test
    void salvarNaoDeveAlterarNadaQuandoUmaValidacaoFalhar() {
        when(prestadorService.buscarOuCriarDoUsuario(usuarioId)).thenReturn(prestador);
        when(localizacaoService.buscarCidadePorId(cidadeId)).thenReturn(cidade);
        when(localizacaoService.buscarCidadesPorIds(any())).thenReturn(Set.of(cidade));
        doThrow(new ValidacaoException("Categoria inexistente ou inativa: escolha entre as categorias ativas."))
                .when(categoriaService).buscarAtivasPorIds(dados.categoriaIds());

        assertThatThrownBy(() -> salvarPerfilPrestadorUseCase.execute(new SalvarPerfilPrestadorDTO(usuarioId, dados)))
                .isInstanceOf(ValidacaoException.class);
        verify(prestadorService, never()).substituirCategoriasERegioes(any(), any(), any());
        verify(prestadorService, never()).salvar(any());
    }

    @Test
    void salvarDeveRejeitarCoordenadasAntesDeConsultarOBanco() {
        doThrow(new ValidacaoException("Informe latitude e longitude juntas."))
                .when(prestadorService).validarCoordenadas(any(), any());

        assertThatThrownBy(() -> salvarPerfilPrestadorUseCase.execute(new SalvarPerfilPrestadorDTO(usuarioId, dados)))
                .isInstanceOf(ValidacaoException.class);
        verify(prestadorService, never()).buscarOuCriarDoUsuario(any());
    }

    @Test
    void buscarDoPrestadorDeveIncluirCoordenadas() {
        when(prestadorService.buscarDoUsuario(usuarioId)).thenReturn(prestador);

        PerfilPrestadorResponseDTO resposta = new BuscarPerfilDoPrestadorUseCase(prestadorService, prestadorMapper).execute(usuarioId);

        assertThat(resposta.latitude()).isNotNull();
        assertThat(resposta.longitude()).isNotNull();
    }

    @Test
    void buscarPublicoDeveOcultarCoordenadasEGerarLinks() {
        prestador.getContatos().add(contatoWhatsapp());
        ServicoModel inativo = new ServicoModel();
        inativo.setAtivo(false);
        prestador.getServicos().add(inativo);
        FotoPrestadorModel foto = new FotoPrestadorModel();
        foto.setUrl("https://imagens.chamaaqui.com.br/prestadores/quadro.jpg");
        foto.setTextoAlternativo("Quadro de energia");
        prestador.getFotos().add(foto);
        when(prestadorService.buscarPublico(prestador.getId())).thenReturn(prestador);

        PerfilPrestadorResponseDTO resposta = new BuscarPerfilPublicoPrestadorUseCase(prestadorService, prestadorMapper).execute(prestador.getId());

        assertThat(resposta.latitude()).isNull();
        assertThat(resposta.longitude()).isNull();
        assertThat(resposta.cidade().uf()).isEqualTo("MG");
        assertThat(resposta.contatos().getFirst().link()).isEqualTo("https://wa.me/5531999998888");
        assertThat(resposta.servicos()).isEmpty();
        assertThat(resposta.fotos()).singleElement()
                .satisfies(dto -> assertThat(dto.textoAlternativo()).isEqualTo("Quadro de energia"));
    }

    private ContatoPrestadorModel contatoWhatsapp() {
        TipoContatoModel whatsapp = new TipoContatoModel();
        whatsapp.setCodigo("WHATSAPP");
        whatsapp.setNome("WhatsApp");
        ContatoPrestadorModel contato = new ContatoPrestadorModel();
        contato.setTipo(whatsapp);
        contato.setValor("31999998888");
        contato.setPrincipal(true);
        return contato;
    }
}
