package com.chamaaqui.api.service.tipocontato;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.tipocontato.TipoContatoModel;
import com.chamaaqui.api.repository.tipocontato.TipoContatoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TipoContatoService {

    private final TipoContatoRepository tipoContatoRepository;

    public List<TipoContatoModel> listarAtivos() {
        return tipoContatoRepository.findAllByAtivoTrueOrderByNome();
    }

    public TipoContatoModel buscarAtivoPorCodigo(String codigo) {
        String codigoNormalizado = codigo.trim().toUpperCase(Locale.ROOT);
        return tipoContatoRepository.findByCodigoAndAtivoTrue(codigoNormalizado)
                .orElseThrow(() -> new ValidacaoException(
                        String.format("Tipo de contato %s inválido.", codigoNormalizado)));
    }
}
