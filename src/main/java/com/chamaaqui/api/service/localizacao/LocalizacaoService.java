package com.chamaaqui.api.service.localizacao;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.localizacao.CidadeModel;
import com.chamaaqui.api.model.localizacao.EstadoModel;
import com.chamaaqui.api.repository.localizacao.CidadeRepository;
import com.chamaaqui.api.repository.localizacao.EstadoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LocalizacaoService {

    private final EstadoRepository estadoRepository;
    private final CidadeRepository cidadeRepository;

    public List<EstadoModel> listarEstados() {
        return estadoRepository.findAll(Sort.by("nome"));
    }

    public EstadoModel buscarEstadoPorSigla(String sigla) {
        String siglaNormalizada = sigla.trim().toUpperCase(Locale.ROOT);
        return estadoRepository.findBySigla(siglaNormalizada)
                .orElseThrow(() -> new EntidadeNaoEncontradaException(
                        String.format("Estado com sigla %s não encontrado.", siglaNormalizada)));
    }

    public CidadeModel buscarCidadePorId(UUID id) {
        return cidadeRepository.findById(id)
                .orElseThrow(() -> new ValidacaoException("Cidade não encontrada."));
    }

    public Set<CidadeModel> buscarCidadesPorIds(Set<UUID> ids) {
        List<CidadeModel> cidades = cidadeRepository.findAllById(ids);
        if (cidades.size() != ids.size()) {
            throw new ValidacaoException("Cidade de atuação não encontrada.");
        }
        return new HashSet<>(cidades);
    }

    public Page<CidadeModel> listarCidades(EstadoModel estado, String nome, Pageable pageable) {
        if (nome == null || nome.isBlank()) {
            return cidadeRepository.findByEstado(estado, pageable);
        }
        return cidadeRepository.findByEstadoAndNomeContainingIgnoreCase(estado, nome.trim(), pageable);
    }
}
