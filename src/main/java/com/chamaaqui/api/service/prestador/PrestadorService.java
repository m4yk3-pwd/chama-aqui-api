package com.chamaaqui.api.service.prestador;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.avaliacao.dto.ResumoAvaliacoesDTO;
import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.contatoprestador.ContatoPrestadorModel;
import com.chamaaqui.api.model.disponibilidade.DisponibilidadeModel;
import com.chamaaqui.api.model.localizacao.CidadeModel;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.prestador.dto.FiltroBuscaPrestadorDTO;
import com.chamaaqui.api.model.prestador.dto.PrestadorEncontradoDTO;
import com.chamaaqui.api.model.prestador.enums.OrdenacaoBuscaPrestadorEnum;
import com.chamaaqui.api.model.servico.ServicoModel;
import com.chamaaqui.api.model.usuario.enums.StatusContaEnum;
import com.chamaaqui.api.repository.prestador.PrestadorRepository;
import com.chamaaqui.api.service.usuario.UsuarioService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PrestadorService {

    private static final String PERFIL_NAO_ENCONTRADO = "Perfil de prestador não encontrado.";

    private final PrestadorRepository prestadorRepository;
    private final UsuarioService usuarioService;

    public PrestadorModel buscarDoUsuario(UUID usuarioId) {
        return prestadorRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new EntidadeNaoEncontradaException(PERFIL_NAO_ENCONTRADO));
    }

    public PrestadorModel buscarOuCriarDoUsuario(UUID usuarioId) {
        return prestadorRepository.findByUsuarioId(usuarioId).orElseGet(() -> {
            PrestadorModel prestador = new PrestadorModel();
            prestador.setUsuario(usuarioService.buscarReferencia(usuarioId));
            return prestador;
        });
    }

    public PrestadorModel buscarPorId(UUID id) {
        return prestadorRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException(PERFIL_NAO_ENCONTRADO));
    }

    public PrestadorModel alterarRemocao(PrestadorModel prestador, boolean remover) {
        if (Boolean.TRUE.equals(prestador.getPerfilRemovido()) == remover) {
            throw new ValidacaoException(remover ? "O perfil já está removido." : "O perfil não está removido.");
        }
        prestador.setPerfilRemovido(remover);
        return prestadorRepository.save(prestador);
    }

    public PrestadorModel buscarPublico(UUID id) {
        PrestadorModel prestador = buscarPorId(id);

        boolean visivel = !Boolean.TRUE.equals(prestador.getPerfilRemovido())
                && prestador.getUsuario().getStatus() == StatusContaEnum.ATIVA;
        if (!visivel) {
            throw new EntidadeNaoEncontradaException(PERFIL_NAO_ENCONTRADO);
        }
        return prestador;
    }

    public PrestadorModel buscarComTravaParaAtualizarNota(UUID id) {
        return prestadorRepository.buscarComTravaParaAtualizacao(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException(PERFIL_NAO_ENCONTRADO));
    }

    public void atualizarNota(PrestadorModel prestador, ResumoAvaliacoesDTO resumo) {
        BigDecimal media = resumo.media() == null
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(resumo.media()).setScale(1, RoundingMode.HALF_UP);
        prestador.setNotaMedia(media);
        prestador.setTotalAvaliacoes(resumo.total() == null ? 0 : resumo.total().intValue());
    }

    public void validarCoordenadas(BigDecimal latitude, BigDecimal longitude) {
        if ((latitude == null) != (longitude == null)) {
            throw new ValidacaoException("Informe latitude e longitude juntas.");
        }
    }

    public void substituirCategoriasERegioes(PrestadorModel prestador, Set<CategoriaModel> categorias,
                                              Set<CidadeModel> regioesAtuacao) {
        prestador.getCategorias().clear();
        prestador.getCategorias().addAll(categorias);
        prestador.getRegioesAtuacao().clear();
        prestador.getRegioesAtuacao().addAll(regioesAtuacao);
    }

    public void substituirContatosEServicos(PrestadorModel prestador, List<ContatoPrestadorModel> contatos,
                                            List<ServicoModel> servicos) {
        prestador.getContatos().clear();
        prestador.getContatos().addAll(contatos);
        prestador.getServicos().clear();
        prestador.getServicos().addAll(servicos);
    }

    public void substituirDisponibilidades(PrestadorModel prestador, List<DisponibilidadeModel> disponibilidades) {
        prestador.getDisponibilidades().clear();
        prestador.getDisponibilidades().addAll(disponibilidades);
    }

    public PrestadorModel salvar(PrestadorModel prestador) {
        return prestadorRepository.save(prestador);
    }

    public OrdenacaoBuscaPrestadorEnum definirOrdenacaoBusca(FiltroBuscaPrestadorDTO filtro) {
        validarCoordenadas(filtro.latitude(), filtro.longitude());
        boolean comLocalizacao = filtro.latitude() != null;

        if (!comLocalizacao && filtro.distanciaMaximaKm() != null) {
            throw new ValidacaoException("Informe latitude e longitude para filtrar por distância.");
        }
        if (!comLocalizacao && filtro.ordenacao() == OrdenacaoBuscaPrestadorEnum.DISTANCIA) {
            throw new ValidacaoException("Informe latitude e longitude para ordenar por distância.");
        }
        if (filtro.ordenacao() != null) {
            return filtro.ordenacao();
        }
        return comLocalizacao ? OrdenacaoBuscaPrestadorEnum.DISTANCIA : OrdenacaoBuscaPrestadorEnum.AVALIACAO;
    }

    public Page<PrestadorEncontradoDTO> buscar(FiltroBuscaPrestadorDTO filtro, OrdenacaoBuscaPrestadorEnum ordenacao,
                                               Pageable pageable) {
        return prestadorRepository.buscar(filtro, ordenacao,
                PageRequest.of(pageable.getPageNumber(), pageable.getPageSize()));
    }
}
