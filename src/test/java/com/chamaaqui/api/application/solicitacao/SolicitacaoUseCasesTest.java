package com.chamaaqui.api.application.solicitacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.chamaaqui.api.application.solicitacao.mapper.SolicitacaoMapper;
import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.servico.ServicoModel;
import com.chamaaqui.api.model.solicitacao.SolicitacaoModel;
import com.chamaaqui.api.model.solicitacao.StatusSolicitacaoEnum;
import com.chamaaqui.api.model.solicitacao.dto.AcaoSolicitacaoDTO;
import com.chamaaqui.api.model.solicitacao.dto.CancelamentoSolicitacaoDTO;
import com.chamaaqui.api.model.solicitacao.dto.CriacaoSolicitacaoDTO;
import com.chamaaqui.api.model.solicitacao.dto.ListagemSolicitacoesDTO;
import com.chamaaqui.api.model.solicitacao.dto.SolicitacaoRequestDTO;
import com.chamaaqui.api.model.solicitacao.dto.SolicitacaoResponseDTO;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.service.avaliacao.AvaliacaoService;
import com.chamaaqui.api.service.prestador.PrestadorService;
import com.chamaaqui.api.service.servico.ServicoService;
import com.chamaaqui.api.service.solicitacao.SolicitacaoService;
import com.chamaaqui.api.service.usuario.UsuarioService;

class SolicitacaoUseCasesTest {

    private final Pageable pageable = PageRequest.of(0, 20);
    private final UUID clienteId = UUID.randomUUID();

    private PrestadorService prestadorService;
    private ServicoService servicoService;
    private SolicitacaoService solicitacaoService;
    private UsuarioService usuarioService;
    private AvaliacaoService avaliacaoService;
    private final SolicitacaoMapper solicitacaoMapper = new SolicitacaoMapper();
    private UsuarioModel cliente;
    private PrestadorModel prestador;
    private SolicitacaoModel solicitacao;

    @BeforeEach
    void setUp() {
        prestadorService = mock(PrestadorService.class);
        servicoService = mock(ServicoService.class);
        solicitacaoService = mock(SolicitacaoService.class);
        usuarioService = mock(UsuarioService.class);
        avaliacaoService = mock(AvaliacaoService.class);

        prestador = new PrestadorModel();
        prestador.setId(UUID.randomUUID());
        prestador.setNomeProfissional("João Eletricista");

        cliente = new UsuarioModel();
        cliente.setId(clienteId);
        cliente.setNome("Maria");
        cliente.setEmail("maria@email.com");

        solicitacao = new SolicitacaoModel();
        solicitacao.setId(UUID.randomUUID());
        solicitacao.setUsuario(cliente);
        solicitacao.setPrestador(prestador);
        solicitacao.setDescricao("Trocar chuveiro");
    }

    @Test
    void criarDeveBuscarPrestadorVisivelEServicoDele() {
        UUID servicoId = UUID.randomUUID();
        ServicoModel servico = new ServicoModel();
        SolicitacaoRequestDTO dados = new SolicitacaoRequestDTO(prestador.getId(), servicoId, "Trocar chuveiro");
        when(prestadorService.buscarPublico(prestador.getId())).thenReturn(prestador);
        when(servicoService.buscarAtivoDoPrestador(servicoId, prestador)).thenReturn(servico);
        when(usuarioService.buscarReferencia(clienteId)).thenReturn(cliente);
        when(solicitacaoService.criar(any(SolicitacaoModel.class))).thenReturn(solicitacao);
        when(solicitacaoService.gerarLinkWhatsapp(solicitacao)).thenReturn("https://wa.me/5531999998888?text=Ol%C3%A1");

        SolicitacaoResponseDTO resposta = criarUseCase().execute(new CriacaoSolicitacaoDTO(clienteId, dados));

        assertThat(resposta.id()).isEqualTo(solicitacao.getId());
        assertThat(resposta.linkWhatsapp()).isEqualTo("https://wa.me/5531999998888?text=Ol%C3%A1");
        assertThat(resposta.prestadorNome()).isEqualTo("João Eletricista");
        assertThat(resposta.clienteEmail()).isEqualTo("maria@email.com");
        InOrder ordem = inOrder(solicitacaoService);
        ordem.verify(solicitacaoService).validarSolicitante(prestador, clienteId);
        ordem.verify(solicitacaoService).criar(argThat(nova -> nova.getUsuario() == cliente
                && nova.getPrestador() == prestador && nova.getServico() == servico
                && "Trocar chuveiro".equals(nova.getDescricao())));
    }

    @Test
    void criarSemServicoNaoDeveConsultarServicos() {
        SolicitacaoRequestDTO dados = new SolicitacaoRequestDTO(prestador.getId(), null, "Orçamento");
        when(prestadorService.buscarPublico(prestador.getId())).thenReturn(prestador);
        when(solicitacaoService.criar(any(SolicitacaoModel.class))).thenReturn(solicitacao);

        criarUseCase().execute(new CriacaoSolicitacaoDTO(clienteId, dados));

        verify(servicoService, never()).buscarAtivoDoPrestador(any(), any());
    }

    @Test
    void criarNaoDeveSalvarQuandoServicoNaoForDoPrestador() {
        UUID servicoId = UUID.randomUUID();
        when(prestadorService.buscarPublico(prestador.getId())).thenReturn(prestador);
        when(servicoService.buscarAtivoDoPrestador(servicoId, prestador))
                .thenThrow(new ValidacaoException("O serviço informado não pertence a este prestador."));

        assertThatThrownBy(() -> criarUseCase().execute(new CriacaoSolicitacaoDTO(clienteId,
                new SolicitacaoRequestDTO(prestador.getId(), servicoId, "Trocar chuveiro"))))
                .isInstanceOf(ValidacaoException.class);
        verify(solicitacaoService, never()).criar(any());
    }

    @Test
    void listarEnviadasDeveRepassarFiltroEConverter() {
        when(solicitacaoService.listarEnviadas(clienteId, StatusSolicitacaoEnum.SOLICITADA, pageable))
                .thenReturn(new PageImpl<>(List.of(solicitacao), pageable, 1));
        when(avaliacaoService.filtrarAvaliadas(List.of(solicitacao.getId()))).thenReturn(Set.of(solicitacao.getId()));

        Page<SolicitacaoResponseDTO> pagina = new ListarSolicitacoesEnviadasUseCase(solicitacaoService, avaliacaoService,
                solicitacaoMapper)
                .execute(new ListagemSolicitacoesDTO(clienteId, StatusSolicitacaoEnum.SOLICITADA, pageable));

        assertThat(pagina.getContent()).extracting(SolicitacaoResponseDTO::id).containsExactly(solicitacao.getId());
        assertThat(pagina.getContent().getFirst().avaliada()).isTrue();
        assertThat(pagina.getContent().getFirst().linkWhatsapp()).isNull();
    }

    @Test
    void listarRecebidasDeveUsarOPerfilDoPrestadorLogado() {
        UUID usuarioPrestadorId = UUID.randomUUID();
        when(prestadorService.buscarDoUsuario(usuarioPrestadorId)).thenReturn(prestador);
        when(solicitacaoService.listarRecebidas(prestador.getId(), null, pageable))
                .thenReturn(new PageImpl<>(List.of(solicitacao), pageable, 1));
        when(avaliacaoService.filtrarAvaliadas(List.of(solicitacao.getId()))).thenReturn(Set.of());

        Page<SolicitacaoResponseDTO> pagina = new ListarSolicitacoesRecebidasUseCase(prestadorService, solicitacaoService,
                avaliacaoService, solicitacaoMapper)
                .execute(new ListagemSolicitacoesDTO(usuarioPrestadorId, null, pageable));

        assertThat(pagina.getTotalElements()).isEqualTo(1);
        assertThat(pagina.getContent().getFirst().avaliada()).isFalse();
    }

    @Test
    void listarRecebidasSemPerfilDeveRetornarNaoEncontrado() {
        UUID usuarioPrestadorId = UUID.randomUUID();
        when(prestadorService.buscarDoUsuario(usuarioPrestadorId))
                .thenThrow(new EntidadeNaoEncontradaException("Perfil de prestador não encontrado."));

        assertThatThrownBy(() -> new ListarSolicitacoesRecebidasUseCase(prestadorService, solicitacaoService,
                avaliacaoService, solicitacaoMapper)
                .execute(new ListagemSolicitacoesDTO(usuarioPrestadorId, null, pageable)))
                .isInstanceOf(EntidadeNaoEncontradaException.class);
        verify(solicitacaoService, never()).listarRecebidas(any(), any(), any());
    }

    @Test
    void buscarConcluirECancelarDevemDelegarAoServiceEConverter() {
        AcaoSolicitacaoDTO acao = new AcaoSolicitacaoDTO(solicitacao.getId(), clienteId);
        when(solicitacaoService.buscarDoParticipante(solicitacao.getId(), clienteId)).thenReturn(solicitacao);
        when(solicitacaoService.concluir(solicitacao.getId(), clienteId)).thenReturn(solicitacao);
        when(solicitacaoService.cancelar(solicitacao.getId(), clienteId, "Desisti")).thenReturn(solicitacao);
        when(avaliacaoService.foiAvaliada(solicitacao.getId())).thenReturn(true);

        SolicitacaoResponseDTO encontrada = new BuscarSolicitacaoUseCase(solicitacaoService, avaliacaoService, solicitacaoMapper)
                .execute(acao);
        assertThat(encontrada.id()).isEqualTo(solicitacao.getId());
        assertThat(encontrada.avaliada()).isTrue();
        assertThat(new ConcluirSolicitacaoUseCase(solicitacaoService, solicitacaoMapper).execute(acao).id()).isEqualTo(solicitacao.getId());
        assertThat(new CancelarSolicitacaoUseCase(solicitacaoService, solicitacaoMapper)
                .execute(new CancelamentoSolicitacaoDTO(solicitacao.getId(), clienteId, "Desisti")).id())
                .isEqualTo(solicitacao.getId());
    }

    private CriarSolicitacaoUseCase criarUseCase() {
        return new CriarSolicitacaoUseCase(prestadorService, servicoService, solicitacaoService, usuarioService,
                solicitacaoMapper);
    }
}
