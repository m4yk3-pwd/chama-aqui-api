package com.chamaaqui.api.service.avaliacao;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.RecursoJaExistenteException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.avaliacao.AvaliacaoModel;
import com.chamaaqui.api.model.avaliacao.dto.ResumoAvaliacoesDTO;
import com.chamaaqui.api.model.solicitacao.SolicitacaoModel;
import com.chamaaqui.api.model.solicitacao.StatusSolicitacaoEnum;
import com.chamaaqui.api.repository.avaliacao.AvaliacaoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AvaliacaoService {

    private static final Sort MAIS_RECENTES_PRIMEIRO = Sort.by(Sort.Direction.DESC, "createdAt");

    private final AvaliacaoRepository avaliacaoRepository;

    public AvaliacaoModel buscarPorId(UUID id) {
        return avaliacaoRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Avaliação não encontrada."));
    }

    public AvaliacaoModel alterarRemocao(AvaliacaoModel avaliacao, boolean remover) {
        if (Boolean.TRUE.equals(avaliacao.getRemovida()) == remover) {
            throw new ValidacaoException(remover ? "A avaliação já está removida." : "A avaliação não está removida.");
        }
        avaliacao.setRemovida(remover);
        return avaliacaoRepository.save(avaliacao);
    }

    public void validarAvaliavel(SolicitacaoModel solicitacao) {
        if (solicitacao.getStatus() != StatusSolicitacaoEnum.CONCLUIDA) {
            throw new ValidacaoException("Só é possível avaliar uma solicitação concluída.");
        }
        if (foiAvaliada(solicitacao.getId())) {
            throw new RecursoJaExistenteException("Esta solicitação já foi avaliada.");
        }
    }

    public boolean foiAvaliada(UUID solicitacaoId) {
        return avaliacaoRepository.existsBySolicitacaoId(solicitacaoId);
    }

    public Set<UUID> filtrarAvaliadas(Collection<UUID> solicitacaoIds) {
        if (solicitacaoIds.isEmpty()) {
            return Set.of();
        }
        return avaliacaoRepository.buscarSolicitacoesAvaliadas(solicitacaoIds);
    }

    public AvaliacaoModel criar(AvaliacaoModel avaliacao) {
        return avaliacaoRepository.save(avaliacao);
    }

    public ResumoAvaliacoesDTO calcularResumo(UUID prestadorId) {
        return avaliacaoRepository.calcularResumo(prestadorId);
    }

    public Page<AvaliacaoModel> listarDoPrestador(UUID prestadorId, Pageable pageable) {
        return avaliacaoRepository.findByPrestadorIdAndRemovidaFalse(prestadorId,
                PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), MAIS_RECENTES_PRIMEIRO));
    }
}
