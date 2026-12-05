package com.chamaaqui.api.service.fotoprestador;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.fotoprestador.FotoPrestadorModel;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.repository.fotoprestador.FotoPrestadorRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FotoPrestadorService {

    public static final int MAXIMO_FOTOS = 10;
    private static final int TAMANHO_MAXIMO_TEXTO_ALTERNATIVO = 255;

    private final FotoPrestadorRepository fotoPrestadorRepository;

    public void validarNovaFoto(PrestadorModel prestador, String textoAlternativo) {
        if (prestador.getFotos().size() >= MAXIMO_FOTOS) {
            throw new ValidacaoException(String.format("O perfil pode ter no máximo %d fotos.", MAXIMO_FOTOS));
        }
        if (textoAlternativo != null && textoAlternativo.trim().length() > TAMANHO_MAXIMO_TEXTO_ALTERNATIVO) {
            throw new ValidacaoException(String.format(
                    "O texto alternativo deve ter no máximo %d caracteres.", TAMANHO_MAXIMO_TEXTO_ALTERNATIVO));
        }
    }

    public FotoPrestadorModel adicionar(PrestadorModel prestador, FotoPrestadorModel foto) {
        foto.setOrdem(proximaOrdem(prestador));
        prestador.getFotos().add(foto);
        return fotoPrestadorRepository.save(foto);
    }

    public FotoPrestadorModel buscarDoPrestador(PrestadorModel prestador, UUID fotoId) {
        return prestador.getFotos().stream()
                .filter(foto -> foto.getId().equals(fotoId))
                .findFirst()
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Foto não encontrada."));
    }

    public void remover(PrestadorModel prestador, FotoPrestadorModel foto) {
        prestador.getFotos().remove(foto);
    }

    private short proximaOrdem(PrestadorModel prestador) {
        int maiorOrdem = prestador.getFotos().stream()
                .mapToInt(FotoPrestadorModel::getOrdem)
                .max()
                .orElse(-1);
        return (short) (maiorOrdem + 1);
    }
}
