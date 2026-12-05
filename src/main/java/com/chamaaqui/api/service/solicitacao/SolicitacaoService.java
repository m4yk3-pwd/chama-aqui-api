package com.chamaaqui.api.service.solicitacao;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.contatoprestador.ContatoPrestadorModel;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.solicitacao.SolicitacaoModel;
import com.chamaaqui.api.model.solicitacao.StatusSolicitacaoEnum;
import com.chamaaqui.api.repository.solicitacao.SolicitacaoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SolicitacaoService {

    private static final String SOLICITACAO_NAO_ENCONTRADA = "Solicitação não encontrada.";
    private static final Sort MAIS_RECENTES_PRIMEIRO = Sort.by(Sort.Direction.DESC, "createdAt");
    private static final String TIPO_WHATSAPP = "WHATSAPP";

    private final SolicitacaoRepository solicitacaoRepository;

    public void validarSolicitante(PrestadorModel prestador, UUID clienteId) {
        if (prestador.getUsuario().getId().equals(clienteId)) {
            throw new ValidacaoException("Não é possível solicitar um serviço ao próprio perfil.");
        }
    }

    public SolicitacaoModel criar(SolicitacaoModel solicitacao) {
        return solicitacaoRepository.save(solicitacao);
    }

    public String gerarLinkWhatsapp(SolicitacaoModel solicitacao) {
        return solicitacao.getPrestador().getContatos().stream()
                .filter(contato -> TIPO_WHATSAPP.equals(contato.getTipo().getCodigo()))
                .min(Comparator.comparing((ContatoPrestadorModel contato) -> !Boolean.TRUE.equals(contato.getPrincipal())))
                .map(contato -> "https://wa.me/55" + contato.getValor() + "?text=" + codificar(montarMensagem(solicitacao)))
                .orElse(null);
    }

    public SolicitacaoModel buscarDoParticipante(UUID solicitacaoId, UUID usuarioId) {
        SolicitacaoModel solicitacao = buscarPorId(solicitacaoId);
        if (!ehCliente(solicitacao, usuarioId) && !ehPrestador(solicitacao, usuarioId)) {
            throw new EntidadeNaoEncontradaException(SOLICITACAO_NAO_ENCONTRADA);
        }
        return solicitacao;
    }

    public SolicitacaoModel concluir(UUID solicitacaoId, UUID prestadorUsuarioId) {
        SolicitacaoModel solicitacao = buscarPorId(solicitacaoId);
        if (!ehPrestador(solicitacao, prestadorUsuarioId)) {
            throw new EntidadeNaoEncontradaException(SOLICITACAO_NAO_ENCONTRADA);
        }
        validarEmAberto(solicitacao, "Só é possível concluir uma solicitação com status SOLICITADA.");

        solicitacao.setStatus(StatusSolicitacaoEnum.CONCLUIDA);
        solicitacao.setConcluidaEm(LocalDateTime.now());
        return solicitacaoRepository.save(solicitacao);
    }

    public SolicitacaoModel buscarDoCliente(UUID solicitacaoId, UUID clienteId) {
        SolicitacaoModel solicitacao = buscarPorId(solicitacaoId);
        if (!ehCliente(solicitacao, clienteId)) {
            throw new EntidadeNaoEncontradaException(SOLICITACAO_NAO_ENCONTRADA);
        }
        return solicitacao;
    }

    public SolicitacaoModel cancelar(UUID solicitacaoId, UUID clienteId, String motivo) {
        SolicitacaoModel solicitacao = buscarDoCliente(solicitacaoId, clienteId);
        validarEmAberto(solicitacao, "Só é possível cancelar uma solicitação com status SOLICITADA.");

        solicitacao.setStatus(StatusSolicitacaoEnum.CANCELADA);
        solicitacao.setCanceladaEm(LocalDateTime.now());
        solicitacao.setMotivoCancelamento(motivo == null || motivo.isBlank() ? null : motivo.trim());
        return solicitacaoRepository.save(solicitacao);
    }

    public Page<SolicitacaoModel> listarEnviadas(UUID clienteId, StatusSolicitacaoEnum status, Pageable pageable) {
        Pageable ordenado = maisRecentesPrimeiro(pageable);
        return status == null
                ? solicitacaoRepository.findByUsuarioId(clienteId, ordenado)
                : solicitacaoRepository.findByUsuarioIdAndStatus(clienteId, status, ordenado);
    }

    public Page<SolicitacaoModel> listarRecebidas(UUID prestadorId, StatusSolicitacaoEnum status, Pageable pageable) {
        Pageable ordenado = maisRecentesPrimeiro(pageable);
        return status == null
                ? solicitacaoRepository.findByPrestadorId(prestadorId, ordenado)
                : solicitacaoRepository.findByPrestadorIdAndStatus(prestadorId, status, ordenado);
    }

    private String montarMensagem(SolicitacaoModel solicitacao) {
        StringBuilder mensagem = new StringBuilder()
                .append("Olá, ").append(solicitacao.getPrestador().getNomeProfissional())
                .append("! Encontrei seu perfil no ChamaAqui e fiz uma solicitação de serviço.\n");
        if (solicitacao.getServico() != null) {
            mensagem.append("\nServiço: ").append(solicitacao.getServico().getTitulo());
        }
        mensagem.append("\nPedido: ").append(solicitacao.getDescricao());
        mensagem.append("\nNome: ").append(solicitacao.getUsuario().getNome());
        return mensagem.toString();
    }

    private String codificar(String texto) {
        return URLEncoder.encode(texto, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private SolicitacaoModel buscarPorId(UUID solicitacaoId) {
        return solicitacaoRepository.findById(solicitacaoId)
                .orElseThrow(() -> new EntidadeNaoEncontradaException(SOLICITACAO_NAO_ENCONTRADA));
    }

    private void validarEmAberto(SolicitacaoModel solicitacao, String mensagem) {
        if (solicitacao.getStatus() != StatusSolicitacaoEnum.SOLICITADA) {
            throw new ValidacaoException(mensagem);
        }
    }

    private boolean ehCliente(SolicitacaoModel solicitacao, UUID usuarioId) {
        return solicitacao.getUsuario().getId().equals(usuarioId);
    }

    private boolean ehPrestador(SolicitacaoModel solicitacao, UUID usuarioId) {
        return solicitacao.getPrestador().getUsuario().getId().equals(usuarioId);
    }

    private Pageable maisRecentesPrimeiro(Pageable pageable) {
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), MAIS_RECENTES_PRIMEIRO);
    }
}
