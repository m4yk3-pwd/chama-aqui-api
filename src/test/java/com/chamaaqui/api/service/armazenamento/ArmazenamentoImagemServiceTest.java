package com.chamaaqui.api.service.armazenamento;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;

import com.chamaaqui.api.config.exception.ArmazenamentoIndisponivelException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.service.armazenamento.adapter.ArmazenamentoAdapter;

class ArmazenamentoImagemServiceTest {

    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0};
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 0};
    private static final String URL_IMAGEM = "https://imagens.chamaaqui.com.br/usuarios/foto.jpg";

    private ArmazenamentoAdapter armazenamentoAdapter;
    private ArmazenamentoImagemService armazenamentoImagemService;

    @BeforeEach
    void setUp() {
        armazenamentoAdapter = mock(ArmazenamentoAdapter.class);
        when(armazenamentoAdapter.configurado()).thenReturn(true);
        when(armazenamentoAdapter.enviar(anyString(), any(byte[].class), anyString()))
                .thenAnswer(invocacao -> "https://imagens.chamaaqui.com.br/" + invocacao.getArgument(0));
        armazenamentoImagemService = new ArmazenamentoImagemService(armazenamentoAdapter);
    }

    @Test
    void deveEnviarImagemComTipoDetectadoPeloConteudoERetornarUrlDoAdapter() {
        String url = armazenamentoImagemService.enviar(arquivo("foto.png", JPEG), ArmazenamentoImagemService.PASTA_USUARIOS);

        ArgumentCaptor<String> caminho = ArgumentCaptor.forClass(String.class);
        verify(armazenamentoAdapter).enviar(caminho.capture(), eq(JPEG), eq("image/jpeg"));
        assertThat(caminho.getValue()).startsWith("usuarios/").endsWith(".jpg");
        assertThat(url).isEqualTo("https://imagens.chamaaqui.com.br/" + caminho.getValue());
    }

    @Test
    void deveAceitarPngEWebp() {
        byte[] webp = "RIFF\0\0\0\0WEBPVP8 ".getBytes(StandardCharsets.US_ASCII);

        assertThat(armazenamentoImagemService.enviar(arquivo("a.png", PNG), "prestadores")).endsWith(".png");
        assertThat(armazenamentoImagemService.enviar(arquivo("b.webp", webp), "prestadores")).endsWith(".webp");
        verify(armazenamentoAdapter).enviar(anyString(), eq(PNG), eq("image/png"));
        verify(armazenamentoAdapter).enviar(anyString(), eq(webp), eq("image/webp"));
    }

    @Test
    void deveRejeitarArquivoVazioOuQueNaoSejaImagemSuportada() {
        byte[] svg = "<svg xmlns=\"http://www.w3.org/2000/svg\"/>".getBytes(StandardCharsets.UTF_8);

        assertThatThrownBy(() -> armazenamentoImagemService.enviar(arquivo("vazio.jpg", new byte[0]), "usuarios"))
                .isInstanceOf(ValidacaoException.class)
                .hasMessage("Envie um arquivo de imagem.");
        assertThatThrownBy(() -> armazenamentoImagemService.enviar(arquivo("imagem.jpg", svg), "usuarios"))
                .isInstanceOf(ValidacaoException.class)
                .hasMessageContaining("JPEG, PNG ou WebP");
        verify(armazenamentoAdapter, never()).enviar(anyString(), any(byte[].class), anyString());
    }

    @Test
    void deveFalharComMensagemClaraQuandoNaoConfigurado() {
        when(armazenamentoAdapter.configurado()).thenReturn(false);

        assertThatThrownBy(() -> armazenamentoImagemService.enviar(arquivo("foto.jpg", JPEG), "usuarios"))
                .isInstanceOf(ArmazenamentoIndisponivelException.class)
                .hasMessage("O armazenamento de imagens não está configurado.");
        verify(armazenamentoAdapter, never()).enviar(anyString(), any(byte[].class), anyString());
    }

    @Test
    void deveTrocarMensagemTecnicaDoAdapterPorMensagemAoUsuario() {
        when(armazenamentoAdapter.enviar(anyString(), any(byte[].class), anyString()))
                .thenThrow(new ArmazenamentoIndisponivelException("Falha ao enviar o arquivo ao R2."));

        assertThatThrownBy(() -> armazenamentoImagemService.enviar(arquivo("foto.jpg", JPEG), "usuarios"))
                .isInstanceOf(ArmazenamentoIndisponivelException.class)
                .hasMessage("Não foi possível salvar a imagem. Tente novamente mais tarde.");
    }

    @Test
    void deveRemoverSomenteImagensDoProprioArmazenamento() {
        String urlExterna = "https://outro-site.com/usuarios/foto.jpg";
        when(armazenamentoAdapter.armazenadoAqui(URL_IMAGEM)).thenReturn(true);
        when(armazenamentoAdapter.armazenadoAqui(urlExterna)).thenReturn(false);

        armazenamentoImagemService.remover(URL_IMAGEM);
        armazenamentoImagemService.remover(urlExterna);
        armazenamentoImagemService.remover(null);

        verify(armazenamentoAdapter).remover(URL_IMAGEM);
        verify(armazenamentoAdapter, never()).remover(urlExterna);
    }

    @Test
    void naoDeveRemoverQuandoNaoConfigurado() {
        when(armazenamentoAdapter.configurado()).thenReturn(false);

        armazenamentoImagemService.remover(URL_IMAGEM);

        verify(armazenamentoAdapter, never()).remover(anyString());
    }

    @Test
    void naoDeveFalharQuandoRemocaoNoAdapterFalhar() {
        when(armazenamentoAdapter.armazenadoAqui(URL_IMAGEM)).thenReturn(true);
        doThrow(new ArmazenamentoIndisponivelException("falha"))
                .when(armazenamentoAdapter).remover(URL_IMAGEM);

        armazenamentoImagemService.remover(URL_IMAGEM);

        verify(armazenamentoAdapter).remover(URL_IMAGEM);
    }

    private MockMultipartFile arquivo(String nome, byte[] conteudo) {
        return new MockMultipartFile("arquivo", nome, "image/jpeg", conteudo);
    }
}
