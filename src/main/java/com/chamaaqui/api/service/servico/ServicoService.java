package com.chamaaqui.api.service.servico;

import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.categoria.CategoriaModel;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.servico.ServicoModel;
import com.chamaaqui.api.repository.servico.ServicoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ServicoService {

    private final ServicoRepository servicoRepository;

    public ServicoModel buscarAtivoDoPrestador(UUID servicoId, PrestadorModel prestador) {
        return servicoRepository.findByIdAndPrestadorIdAndAtivoTrue(servicoId, prestador.getId())
                .orElseThrow(() -> new ValidacaoException("O serviço informado não pertence a este prestador."));
    }

    public CategoriaModel buscarCategoriaDoPerfil(UUID categoriaId, String tituloServico,
                                                  Set<CategoriaModel> categoriasDoPerfil) {
        return categoriasDoPerfil.stream()
                .filter(categoria -> categoria.getId().equals(categoriaId))
                .findFirst()
                .orElseThrow(() -> new ValidacaoException(String.format(
                        "A categoria do serviço \"%s\" deve estar entre as categorias do perfil.", tituloServico.trim())));
    }
}
