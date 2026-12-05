package com.chamaaqui.api.application.contatoprestador.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.chamaaqui.api.model.contatoprestador.ContatoPrestadorModel;
import com.chamaaqui.api.model.contatoprestador.dto.ContatoPrestadorRequestDTO;
import com.chamaaqui.api.model.contatoprestador.dto.ContatoPrestadorResponseDTO;
import com.chamaaqui.api.model.prestador.PrestadorModel;
import com.chamaaqui.api.model.tipocontato.TipoContatoModel;

class ContatoPrestadorMapperTest {

    private final ContatoPrestadorMapper contatoPrestadorMapper = new ContatoPrestadorMapper();

    @ParameterizedTest
    @CsvSource({
            "WHATSAPP, 31999998888, https://wa.me/5531999998888",
            "TELEFONE, 3135511234, tel:+553135511234",
            "EMAIL, joao@email.com, mailto:joao@email.com",
            "INSTAGRAM, joao.eletrica, https://instagram.com/joao.eletrica",
            "SITE, https://joao.com.br, https://joao.com.br"
    })
    void deveGerarLinkDeContatoDiretoPorTipo(String codigo, String valor, String linkEsperado) {
        ContatoPrestadorResponseDTO resposta = contatoPrestadorMapper.paraResponse(contato(codigo, valor));

        assertThat(resposta.tipo()).isEqualTo(codigo);
        assertThat(resposta.valor()).isEqualTo(valor);
        assertThat(resposta.link()).isEqualTo(linkEsperado);
    }

    @Test
    void naoDeveGerarLinkParaTipoSemRegra() {
        assertThat(contatoPrestadorMapper.paraResponse(contato("OUTRO", "Telegram: @joao")).link()).isNull();
    }

    @Test
    void deveCriarModelComTipoResolvidoEPrincipalFalsoQuandoNaoInformado() {
        PrestadorModel prestador = new PrestadorModel();
        TipoContatoModel tipo = tipo("WHATSAPP");

        ContatoPrestadorModel contato = contatoPrestadorMapper.paraModel(
                new ContatoPrestadorRequestDTO("whatsapp", " (31) 99999-8888 ", null), prestador, tipo);

        assertThat(contato.getPrestador()).isSameAs(prestador);
        assertThat(contato.getTipo()).isSameAs(tipo);
        assertThat(contato.getValor()).isEqualTo("(31) 99999-8888");
        assertThat(contato.getPrincipal()).isFalse();
    }

    private ContatoPrestadorModel contato(String codigo, String valor) {
        ContatoPrestadorModel contato = new ContatoPrestadorModel();
        contato.setTipo(tipo(codigo));
        contato.setValor(valor);
        contato.setPrincipal(true);
        return contato;
    }

    private TipoContatoModel tipo(String codigo) {
        TipoContatoModel tipo = new TipoContatoModel();
        tipo.setCodigo(codigo);
        tipo.setNome(codigo);
        return tipo;
    }
}
