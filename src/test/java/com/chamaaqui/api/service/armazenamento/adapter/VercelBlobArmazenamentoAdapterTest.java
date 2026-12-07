package com.chamaaqui.api.service.armazenamento.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.chamaaqui.api.config.armazenamento.VercelBlobProperties;
import com.chamaaqui.api.config.exception.ArmazenamentoIndisponivelException;

class VercelBlobArmazenamentoAdapterTest {

    private static final String TOKEN = "vercel_blob_rw_AbC123_segredo";
    private static final String URL_API = "https://vercel.com/api/blob";
    private static final String URL_IMAGEM = "https://abc123.public.blob.vercel-storage.com/usuarios/foto.jpg";
    private static final byte[] CONTEUDO = {1, 2, 3};

    private MockRestServiceServer servidor;
    private VercelBlobArmazenamentoAdapter adapter;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(URL_API);
        servidor = MockRestServiceServer.bindTo(builder).build();
        adapter = new VercelBlobArmazenamentoAdapter(builder.build(), new VercelBlobProperties(TOKEN, null));
    }

    @Test
    void deveEnviarArquivoPublicoSemSufixoAleatorioERetornarUrlDoBlob() {
        servidor.expect(requestTo(URL_API + "/?pathname=usuarios%2Ffoto.jpg"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(header("Authorization", "Bearer " + TOKEN))
                .andExpect(header("x-api-version", "13"))
                .andExpect(header("x-vercel-blob-store-id", "AbC123"))
                .andExpect(header("x-vercel-blob-access", "public"))
                .andExpect(header("x-content-type", "image/jpeg"))
                .andExpect(header("x-add-random-suffix", "0"))
                .andExpect(content().bytes(CONTEUDO))
                .andRespond(withSuccess("""
                        {"url":"%s","downloadUrl":"%s?download=1","pathname":"usuarios/foto.jpg",
                         "contentType":"image/jpeg","contentDisposition":"inline","etag":"\\"abc\\""}
                        """.formatted(URL_IMAGEM, URL_IMAGEM), MediaType.APPLICATION_JSON));

        String url = adapter.enviar("usuarios/foto.jpg", CONTEUDO, "image/jpeg");

        assertThat(url).isEqualTo(URL_IMAGEM);
        servidor.verify();
    }

    @Test
    void deveConverterErroDoVercelBlobEmArmazenamentoIndisponivel() {
        servidor.expect(requestTo(URL_API + "/?pathname=usuarios%2Ffoto.jpg")).andRespond(withServerError());

        assertThatThrownBy(() -> adapter.enviar("usuarios/foto.jpg", CONTEUDO, "image/jpeg"))
                .isInstanceOf(ArmazenamentoIndisponivelException.class);
    }

    @Test
    void deveRemoverEnviandoAUrlNoCorpo() {
        servidor.expect(requestTo(URL_API + "/delete"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer " + TOKEN))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json("{\"urls\":[\"" + URL_IMAGEM + "\"]}"))
                .andRespond(withSuccess());

        adapter.remover(URL_IMAGEM);

        servidor.verify();
    }

    @Test
    void deveConverterFalhaNaRemocaoEmArmazenamentoIndisponivel() {
        servidor.expect(requestTo(URL_API + "/delete")).andRespond(withServerError());

        assertThatThrownBy(() -> adapter.remover(URL_IMAGEM)).isInstanceOf(ArmazenamentoIndisponivelException.class);
    }

    @Test
    void deveReconhecerSomenteUrlsDoProprioStore() {
        assertThat(adapter.armazenadoAqui(URL_IMAGEM)).isTrue();
        assertThat(adapter.armazenadoAqui("https://outrostore.public.blob.vercel-storage.com/usuarios/foto.jpg")).isFalse();
        assertThat(adapter.armazenadoAqui("https://outro-site.com/usuarios/foto.jpg")).isFalse();
        assertThat(adapter.armazenadoAqui("url inválida")).isFalse();
    }

    @Test
    void deveIndicarSeEstaConfiguradoPeloToken() {
        assertThat(adapter.configurado()).isTrue();
        assertThat(new VercelBlobProperties("", null).configurado()).isFalse();
        assertThat(new VercelBlobProperties("token-invalido", null).configurado()).isFalse();
    }
}
