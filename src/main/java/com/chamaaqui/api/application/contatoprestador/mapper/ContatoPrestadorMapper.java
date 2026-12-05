package com.chamaaqui.api.application.contatoprestador.mapper;

import org.springframework.stereotype.Component;

import com.chamaaqui.api.model.contatoprestador.ContatoPrestadorModel;
import com.chamaaqui.api.model.contatoprestador.dto.ContatoPrestadorRequestDTO;
import com.chamaaqui.api.model.contatoprestador.dto.ContatoPrestadorResponseDTO;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.tipocontato.TipoContatoModel;

@Component
public class ContatoPrestadorMapper {

    public ContatoPrestadorResponseDTO paraResponse(ContatoPrestadorModel contato) {
        String codigo = contato.getTipo().getCodigo();
        return new ContatoPrestadorResponseDTO(
                codigo,
                contato.getTipo().getNome(),
                contato.getValor(),
                contato.getPrincipal(),
                gerarLink(codigo, contato.getValor()));
    }

    public ContatoPrestadorModel paraModel(ContatoPrestadorRequestDTO dados, PrestadorModel prestador,
                                           TipoContatoModel tipo) {
        ContatoPrestadorModel contato = new ContatoPrestadorModel();
        contato.setPrestador(prestador);
        contato.setTipo(tipo);
        contato.setValor(dados.valor().trim());
        contato.setPrincipal(Boolean.TRUE.equals(dados.principal()));
        return contato;
    }

    private String gerarLink(String codigoTipo, String valor) {
        return switch (codigoTipo) {
            case "WHATSAPP" -> "https://wa.me/55" + valor;
            case "TELEFONE" -> "tel:+55" + valor;
            case "EMAIL" -> "mailto:" + valor;
            case "INSTAGRAM" -> "https://instagram.com/" + valor;
            case "SITE" -> valor;
            default -> null;
        };
    }
}
