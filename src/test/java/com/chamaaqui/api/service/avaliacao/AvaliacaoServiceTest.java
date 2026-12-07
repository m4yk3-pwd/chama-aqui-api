package com.chamaaqui.api.service.avaliacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.Optional;
import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.RecursoJaExistenteException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.avaliacao.AvaliacaoModel;
import com.chamaaqui.api.model.avaliacao.dto.ResumoAvaliacoesDTO;
import com.chamaaqui.api.model.solicitacao.SolicitacaoModel;
import com.chamaaqui.api.model.solicitacao.StatusSolicitacaoEnum;
import com.chamaaqui.api.model.usuario.UsuarioModel;
import com.chamaaqui.api.repository.avaliacao.AvaliacaoRepository;

@ExtendWith(MockitoExtension.class)
class AvaliacaoServiceTest {

    @Mock
    private AvaliacaoRepository avaliacaoRepository;

    @InjectMocks
    private AvaliacaoService avaliacaoService;

    private SolicitacaoModel solicitacao;

    @BeforeEach
    void setUp() {
        solicitacao = new SolicitacaoModel();
        solicitacao.setId(UUID.randomUUID());
        solicitacao.setUsuario(new UsuarioModel());
        solicitacao.setStatus(StatusSolicitacaoEnum.CONCLUIDA);
    }

    @Test
    void deveFiltrarSolicitacoesAvaliadas() {
        UUID avaliada = UUID.randomUUID();
        List<UUID> ids = List.of(avaliada, UUID.randomUUID());
        when(avaliacaoRepository.buscarSolicitacoesAvaliadas(ids)).thenReturn(Set.of(avaliada));

        assertThat(avaliacaoService.filtrarAvaliadas(ids)).containsExactly(avaliada);
    }

    @Test
    void naoDeveConsultarAvaliadasQuandoNaoHouverSolicitacoes() {
        assertThat(avaliacaoService.filtrarAvaliadas(List.of())).isEmpty();

        verify(avaliacaoRepository, never()).buscarSolicitacoesAvaliadas(any());
    }

    @Test
    void deveInformarSeSolicitacaoFoiAvaliada() {
        when(avaliacaoRepository.existsBySolicitacaoId(solicitacao.getId())).thenReturn(true);

        assertThat(avaliacaoService.foiAvaliada(solicitacao.getId())).isTrue();
    }

    @Test
    void deveAceitarSolicitacaoConcluidaAindaNaoAvaliada() {
        when(avaliacaoRepository.existsBySolicitacaoId(solicitacao.getId())).thenReturn(false);

        assertThatCode(() -> avaliacaoService.validarAvaliavel(solicitacao)).doesNotThrowAnyException();
    }

    @Test
    void deveRejeitarSolicitacaoNaoConcluida() {
        solicitacao.setStatus(StatusSolicitacaoEnum.SOLICITADA);
        assertThatThrownBy(() -> avaliacaoService.validarAvaliavel(solicitacao))
                .isInstanceOf(ValidacaoException.class);

        solicitacao.setStatus(StatusSolicitacaoEnum.CANCELADA);
        assertThatThrownBy(() -> avaliacaoService.validarAvaliavel(solicitacao))
                .isInstanceOf(ValidacaoException.class);
        verify(avaliacaoRepository, never()).existsBySolicitacaoId(any());
    }

    @Test
    void deveRejeitarSegundaAvaliacaoDaMesmaSolicitacao() {
        when(avaliacaoRepository.existsBySolicitacaoId(solicitacao.getId())).thenReturn(true);

        assertThatThrownBy(() -> avaliacaoService.validarAvaliavel(solicitacao))
                .isInstanceOf(RecursoJaExistenteException.class)
                .hasMessage("Esta solicitação já foi avaliada.");
    }

    @Test
    void deveSalvarAvaliacao() {
        AvaliacaoModel avaliacao = new AvaliacaoModel();
        when(avaliacaoRepository.save(avaliacao)).thenReturn(avaliacao);

        assertThat(avaliacaoService.criar(avaliacao)).isSameAs(avaliacao);
        assertThat(avaliacao.getRemovida()).isFalse();
    }

    @Test
    void deveDelegarResumoEListagemDasMaisRecentes() {
        UUID prestadorId = UUID.randomUUID();
        ResumoAvaliacoesDTO resumo = new ResumoAvaliacoesDTO(4.5, 2L);
        PageRequest maisRecentes = PageRequest.of(1, 10, Sort.by(Sort.Direction.DESC, "createdAt"));
        when(avaliacaoRepository.calcularResumo(prestadorId)).thenReturn(resumo);
        when(avaliacaoRepository.findByPrestadorIdAndRemovidaFalse(prestadorId, maisRecentes))
                .thenReturn(new PageImpl<>(List.of()));

        assertThat(avaliacaoService.calcularResumo(prestadorId)).isSameAs(resumo);
        avaliacaoService.listarDoPrestador(prestadorId, PageRequest.of(1, 10, Sort.by("nota")));

        verify(avaliacaoRepository).findByPrestadorIdAndRemovidaFalse(prestadorId, maisRecentes);
    }

    @Test
    void deveRemoverERestaurarAvaliacao() {
        AvaliacaoModel avaliacao = new AvaliacaoModel();
        when(avaliacaoRepository.save(avaliacao)).thenReturn(avaliacao);

        avaliacaoService.alterarRemocao(avaliacao, true);
        assertThat(avaliacao.getRemovida()).isTrue();

        avaliacaoService.alterarRemocao(avaliacao, false);
        assertThat(avaliacao.getRemovida()).isFalse();
    }

    @Test
    void naoDeveRemoverAvaliacaoJaRemovidaNemRestaurarAvaliacaoVisivel() {
        AvaliacaoModel removida = new AvaliacaoModel();
        removida.setRemovida(true);

        assertThatThrownBy(() -> avaliacaoService.alterarRemocao(removida, true))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("A avaliação já está removida.");
        assertThatThrownBy(() -> avaliacaoService.alterarRemocao(new AvaliacaoModel(), false))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("A avaliação não está removida.");
        verify(avaliacaoRepository, never()).save(any());
    }

    @Test
    void buscarPorIdDeveLancarNaoEncontradaQuandoNaoExistir() {
        UUID id = UUID.randomUUID();
        when(avaliacaoRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> avaliacaoService.buscarPorId(id))
                .isInstanceOf(EntidadeNaoEncontradaException.class);
    }
}
