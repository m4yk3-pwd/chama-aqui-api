package com.chamaaqui.api.service.perfil;

import org.springframework.stereotype.Service;

import com.chamaaqui.api.config.exception.EntidadeNaoEncontradaException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.perfil.PerfilModel;
import com.chamaaqui.api.repository.perfil.PerfilRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PerfilService {

    public static final String CODIGO_ADMINISTRADOR = "ADMINISTRADOR";

    private final PerfilRepository perfilRepository;

    public PerfilModel buscarPorCodigo(String codigo) {
        return perfilRepository.findByCodigo(codigo)
                .orElseThrow(() -> new EntidadeNaoEncontradaException(
                        String.format("Perfil %s não encontrado.", codigo)));
    }

    public PerfilModel buscarAutoatribuivelPorCodigo(String codigo) {
        PerfilModel perfil = buscarPorCodigo(codigo);

        if (!Boolean.TRUE.equals(perfil.getAutoatribuivel())) {
            throw new ValidacaoException(String.format("O perfil %s não pode ser escolhido no cadastro.", codigo));
        }
        return perfil;
    }
}
