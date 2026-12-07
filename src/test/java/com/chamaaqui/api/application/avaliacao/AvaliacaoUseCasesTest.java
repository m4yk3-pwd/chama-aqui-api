package com.chamaaqui.api.application.avaliacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.chamaaqui.api.application.avaliacao.mapper.AvaliacaoMapper;
import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.RecursoJaExistenteException;
import com.chamaaqui.api.model.avaliacao.AvaliacaoModel;
import com.chamaaqui.api.model.avaliacao.dto.AvaliacaoRequestDTO;
import com.chamaaqui.api.model.avaliacao.dto.AvaliacaoResponseDTO;
import com.chamaaqui.api.model.avaliacao.dto.CriacaoAvaliacaoDTO;
import com.chamaaqui.api.model.avaliacao.dto.ListagemAvaliacoesDTO;
import com.chamaaqui.api.model.avaliacao.dto.ResumoAvaliacoesDTO;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.solicitacao.SolicitacaoModel;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.service.avaliacao.AvaliacaoService;
import com.chamaaqui.api.service.prestador.PrestadorService;
import com.chamaaqui.api.service.solicitacao.SolicitacaoService;

class AvaliacaoUseCasesTest {

    private final UUID clienteId = UUID.randomUUID();

    private SolicitacaoService solicitacaoService;
    private PrestadorService prestadorService;
    private AvaliacaoService avaliacaoService;
    private AvaliarPrestadorUseCase avaliarPrestadorUseCase;

    private PrestadorModel prestador;
    private SolicitacaoModel solicitacao;
    private AvaliacaoModel avaliacao;

    @BeforeEach
    void setUp() {
        solicitacaoService = mock(SolicitacaoService.class);
        prestadorService = mock(PrestadorService.class);
        avaliacaoService = mock(AvaliacaoService.class);
        avaliarPrestadorUseCase = new AvaliarPrestadorUseCase(solicitacaoService, prestadorService, avaliacaoService,
                new AvaliacaoMapper());

        prestador = new PrestadorModel();
        prestador.setId(UUID.randomUUID());
        UsuarioModel cliente = new UsuarioModel();
        cliente.setNome("Maria da Silva");
        solicitacao = new SolicitacaoModel();
        solicitacao.setId(UUID.randomUUID());
        solicitacao.setUsuario(cliente);
        solicitacao.setPrestador(prestador);

        avaliacao = new AvaliacaoModel();
        avaliacao.setId(UUID.randomUUID());
        avaliacao.setSolicitacao(solicitacao);
        avaliacao.setUsuario(cliente);
        avaliacao.setNota((short) 5);
    }

    @Test
    void avaliarDeveTravarPrestadorValidarCriarERecalcularNota() {
        AvaliacaoRequestDTO dados = new AvaliacaoRequestDTO(solicitacao.getId(), 5, "Ótimo");
        ResumoAvaliacoesDTO resumo = new ResumoAvaliacoesDTO(4.5, 2L);
        when(solicitacaoService.buscarDoCliente(solicitacao.getId(), clienteId)).thenReturn(solicitacao);
        when(prestadorService.buscarComTravaParaAtualizarNota(prestador.getId())).thenReturn(prestador);
        when(avaliacaoService.criar(any(AvaliacaoModel.class))).thenReturn(avaliacao);
        when(avaliacaoService.calcularResumo(prestador.getId())).thenReturn(resumo);

        AvaliacaoResponseDTO resposta = avaliarPrestadorUseCase.execute(new CriacaoAvaliacaoDTO(clienteId, dados));

        assertThat(resposta.id()).isEqualTo(avaliacao.getId());
        assertThat(resposta.autor()).isEqualTo("Maria");
        InOrder ordem = inOrder(solicitacaoService, prestadorService, avaliacaoService);
        ordem.verify(solicitacaoService).buscarDoCliente(solicitacao.getId(), clienteId);
        ordem.verify(prestadorService).buscarComTravaParaAtualizarNota(prestador.getId());
        ordem.verify(avaliacaoService).validarAvaliavel(solicitacao);
        ordem.verify(avaliacaoService).criar(argThat(nova -> nova.getSolicitacao() == solicitacao
                && nova.getPrestador() == prestador && nova.getNota() == 5 && "Ótimo".equals(nova.getComentario())));
        ordem.verify(avaliacaoService).calcularResumo(prestador.getId());
        ordem.verify(prestadorService).atualizarNota(prestador, resumo);
    }

    @Test
    void avaliarNaoDeveCriarNemRecalcularQuandoJaAvaliada() {
        when(solicitacaoService.buscarDoCliente(solicitacao.getId(), clienteId)).thenReturn(solicitacao);
        when(prestadorService.buscarComTravaParaAtualizarNota(prestador.getId())).thenReturn(prestador);
        doThrow(new RecursoJaExistenteException("Esta solicitação já foi avaliada."))
                .when(avaliacaoService).validarAvaliavel(solicitacao);

        assertThatThrownBy(() -> avaliarPrestadorUseCase.execute(new CriacaoAvaliacaoDTO(clienteId,
                new AvaliacaoRequestDTO(solicitacao.getId(), 4, null))))
                .isInstanceOf(RecursoJaExistenteException.class);
        verify(avaliacaoService, never()).criar(any());
        verify(prestadorService, never()).atualizarNota(any(), any());
    }

    @Test
    void avaliarSolicitacaoDeOutroClienteDeveRetornarNaoEncontrada() {
        when(solicitacaoService.buscarDoCliente(solicitacao.getId(), clienteId))
                .thenThrow(new EntidadeNaoEncontradaException("Solicitação não encontrada."));

        assertThatThrownBy(() -> avaliarPrestadorUseCase.execute(new CriacaoAvaliacaoDTO(clienteId,
                new AvaliacaoRequestDTO(solicitacao.getId(), 4, null))))
                .isInstanceOf(EntidadeNaoEncontradaException.class);
        verify(prestadorService, never()).buscarComTravaParaAtualizarNota(any());
    }

    @Test
    void listarDeveExigirPrestadorVisivelEConverter() {
        Pageable pageable = PageRequest.of(0, 20);
        when(prestadorService.buscarPublico(prestador.getId())).thenReturn(prestador);
        when(avaliacaoService.listarDoPrestador(prestador.getId(), pageable))
                .thenReturn(new PageImpl<>(List.of(avaliacao), pageable, 1));

        Page<AvaliacaoResponseDTO> pagina = new ListarAvaliacoesPrestadorUseCase(prestadorService, avaliacaoService, new AvaliacaoMapper())
                .execute(new ListagemAvaliacoesDTO(prestador.getId(), pageable));

        assertThat(pagina.getContent()).extracting(AvaliacaoResponseDTO::nota).containsExactly((short) 5);
    }

    @Test
    void listarDePrestadorOcultoDeveRetornarNaoEncontrado() {
        when(prestadorService.buscarPublico(prestador.getId()))
                .thenThrow(new EntidadeNaoEncontradaException("Perfil de prestador não encontrado."));

        assertThatThrownBy(() -> new ListarAvaliacoesPrestadorUseCase(prestadorService, avaliacaoService, new AvaliacaoMapper())
                .execute(new ListagemAvaliacoesDTO(prestador.getId(), PageRequest.of(0, 20))))
                .isInstanceOf(EntidadeNaoEncontradaException.class);
        verify(avaliacaoService, never()).listarDoPrestador(any(), any());
    }
}
