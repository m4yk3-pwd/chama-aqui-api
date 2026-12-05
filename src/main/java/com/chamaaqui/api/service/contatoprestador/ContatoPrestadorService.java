package com.chamaaqui.api.service.contatoprestador;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.contatoprestador.ContatoPrestadorModel;

@Service
public class ContatoPrestadorService {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern USUARIO_INSTAGRAM = Pattern.compile("^[A-Za-z0-9._]{1,30}$");
    private static final Pattern PREFIXO_INSTAGRAM = Pattern.compile("^(https?://)?(www\\.)?instagram\\.com/",
            Pattern.CASE_INSENSITIVE);

    public void validarENormalizar(List<ContatoPrestadorModel> contatos) {
        long quantidadePrincipais = contatos.stream().filter(contato -> Boolean.TRUE.equals(contato.getPrincipal())).count();
        if (quantidadePrincipais > 1) {
            throw new ValidacaoException("Marque apenas um contato como principal.");
        }

        Set<String> contatosInformados = new HashSet<>();
        for (ContatoPrestadorModel contato : contatos) {
            String codigoTipo = contato.getTipo().getCodigo();
            contato.setValor(normalizarValor(codigoTipo, contato.getValor()));

            if (!contatosInformados.add(codigoTipo + ":" + contato.getValor())) {
                throw new ValidacaoException("Há contatos repetidos.");
            }
        }

        if (quantidadePrincipais == 0 && !contatos.isEmpty()) {
            contatos.getFirst().setPrincipal(true);
        }
    }

    public String normalizarValor(String codigoTipo, String valor) {
        String valorLimpo = valor.trim();
        return switch (codigoTipo) {
            case "WHATSAPP", "TELEFONE" -> normalizarTelefone(valorLimpo);
            case "EMAIL" -> normalizarEmail(valorLimpo);
            case "INSTAGRAM" -> normalizarInstagram(valorLimpo);
            case "SITE" -> normalizarSite(valorLimpo);
            default -> valorLimpo;
        };
    }

    private String normalizarTelefone(String valor) {
        String digitos = valor.replaceAll("\\D", "");
        if (digitos.startsWith("55") && (digitos.length() == 12 || digitos.length() == 13)) {
            digitos = digitos.substring(2);
        }
        if (digitos.length() != 10 && digitos.length() != 11) {
            throw new ValidacaoException("Telefone ou WhatsApp deve ter DDD e número, com 10 ou 11 dígitos.");
        }
        return digitos;
    }

    private String normalizarEmail(String valor) {
        String email = valor.toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(email).matches()) {
            throw new ValidacaoException("E-mail de contato inválido.");
        }
        return email;
    }

    private String normalizarInstagram(String valor) {
        String usuario = PREFIXO_INSTAGRAM.matcher(valor).replaceFirst("")
                .replaceFirst("^@", "")
                .replaceAll("/+$", "");
        if (!USUARIO_INSTAGRAM.matcher(usuario).matches()) {
            throw new ValidacaoException("Usuário do Instagram inválido.");
        }
        return usuario;
    }

    private String normalizarSite(String valor) {
        String site = valor.matches("(?i)^https?://.*") ? valor : "https://" + valor;
        try {
            URI uri = new URI(site);
            if (uri.getHost() == null || !uri.getHost().contains(".")) {
                throw new ValidacaoException("Endereço do site inválido.");
            }
        } catch (URISyntaxException ex) {
            throw new ValidacaoException("Endereço do site inválido.");
        }
        return site;
    }
}
