package com.chamaaqui.api.service.contatoprestador;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.model.contatoprestador.ContatoPrestadorModel;
import com.chamaaqui.api.model.tipocontato.TipoContatoModel;

class ContatoPrestadorServiceTest {

    private final ContatoPrestadorService contatoPrestadorService = new ContatoPrestadorService();

    @Test
    void deveNormalizarTelefoneEWhatsapp() {
        assertThat(contatoPrestadorService.normalizarValor("WHATSAPP", "+55 (31) 99999-8888")).isEqualTo("31999998888");
        assertThat(contatoPrestadorService.normalizarValor("TELEFONE", "(31) 3551-1234")).isEqualTo("3135511234");
    }

    @Test
    void deveRejeitarTelefoneSemDddOuComDigitosDeMais() {
        assertThatThrownBy(() -> contatoPrestadorService.normalizarValor("WHATSAPP", "99999-8888"))
                .isInstanceOf(ValidacaoException.class);
        assertThatThrownBy(() -> contatoPrestadorService.normalizarValor("TELEFONE", "319999988881"))
                .isInstanceOf(ValidacaoException.class);
    }

    @Test
    void deveNormalizarEValidarEmail() {
        assertThat(contatoPrestadorService.normalizarValor("EMAIL", " Joao@Email.com ")).isEqualTo("joao@email.com");
        assertThatThrownBy(() -> contatoPrestadorService.normalizarValor("EMAIL", "joao@email"))
                .isInstanceOf(ValidacaoException.class);
    }

    @Test
    void deveExtrairUsuarioDoInstagram() {
        assertThat(contatoPrestadorService.normalizarValor("INSTAGRAM", "@joao.eletrica")).isEqualTo("joao.eletrica");
        assertThat(contatoPrestadorService.normalizarValor("INSTAGRAM", "https://www.instagram.com/joao_eletrica/"))
                .isEqualTo("joao_eletrica");
        assertThatThrownBy(() -> contatoPrestadorService.normalizarValor("INSTAGRAM", "joão eletrica"))
                .isInstanceOf(ValidacaoException.class);
    }

    @Test
    void deveCompletarEValidarSite() {
        assertThat(contatoPrestadorService.normalizarValor("SITE", "joaoeletrica.com.br")).isEqualTo("https://joaoeletrica.com.br");
        assertThat(contatoPrestadorService.normalizarValor("SITE", "http://joao.com")).isEqualTo("http://joao.com");
        assertThatThrownBy(() -> contatoPrestadorService.normalizarValor("SITE", "sem-dominio"))
                .isInstanceOf(ValidacaoException.class);
    }

    @Test
    void deveManterValorDeTiposSemRegraEspecifica() {
        assertThat(contatoPrestadorService.normalizarValor("OUTRO", "  Telegram: @joao  ")).isEqualTo("Telegram: @joao");
    }

    @Test
    void deveMarcarOPrimeiroComoPrincipalQuandoNenhumForInformado() {
        List<ContatoPrestadorModel> contatos = List.of(
                contato("WHATSAPP", "(31) 99999-8888", false),
                contato("EMAIL", " Joao@Email.com ", false));

        contatoPrestadorService.validarENormalizar(contatos);

        assertThat(contatos).extracting(ContatoPrestadorModel::getPrincipal).containsExactly(true, false);
        assertThat(contatos).extracting(ContatoPrestadorModel::getValor).containsExactly("31999998888", "joao@email.com");
    }

    @Test
    void deveRespeitarOPrincipalInformado() {
        List<ContatoPrestadorModel> contatos = List.of(
                contato("WHATSAPP", "31999998888", false),
                contato("EMAIL", "joao@email.com", true));

        contatoPrestadorService.validarENormalizar(contatos);

        assertThat(contatos).extracting(ContatoPrestadorModel::getPrincipal).containsExactly(false, true);
    }

    @Test
    void deveRejeitarMaisDeUmPrincipal() {
        assertThatThrownBy(() -> contatoPrestadorService.validarENormalizar(List.of(
                contato("WHATSAPP", "31999998888", true),
                contato("EMAIL", "joao@email.com", true))))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("Marque apenas um contato como principal.");
    }

    @Test
    void deveRejeitarContatosRepetidosAposNormalizacao() {
        assertThatThrownBy(() -> contatoPrestadorService.validarENormalizar(List.of(
                contato("WHATSAPP", "(31) 99999-8888", false),
                contato("WHATSAPP", "+5531999998888", false))))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("Há contatos repetidos.");
    }

    private ContatoPrestadorModel contato(String codigoTipo, String valor, boolean principal) {
        TipoContatoModel tipo = new TipoContatoModel();
        tipo.setCodigo(codigoTipo);
        ContatoPrestadorModel contato = new ContatoPrestadorModel();
        contato.setTipo(tipo);
        contato.setValor(valor);
        contato.setPrincipal(principal);
        return contato;
    }
}
