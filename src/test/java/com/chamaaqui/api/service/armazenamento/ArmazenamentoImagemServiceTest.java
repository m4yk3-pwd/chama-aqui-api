package com.chamaaqui.api.service.armazenamento;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;

import com.chamaaqui.api.config.armazenamento.R2Properties;
import com.chamaaqui.api.config.exception.ArmazenamentoIndisponivelException;
import com.chamaaqui.api.config.exception.ValidacaoException;

import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

class ArmazenamentoImagemServiceTest {

    private static final String URL_PUBLICA = "https://imagens.chamaaqui.com.br";
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0};
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 0};

    private final R2Properties configurado =
            new R2Properties("conta", "chave", "segredo", "chamaaqui", URL_PUBLICA + "/");

    private S3Client s3Client;
    private ArmazenamentoImagemService armazenamentoImagemService;

    @BeforeEach
    void setUp() {
        s3Client = mock(S3Client.class);
        armazenamentoImagemService = new ArmazenamentoImagemService(s3Client, configurado);
    }

    @Test
    void deveEnviarImagemComTipoDetectadoPeloConteudoERetornarUrlPublica() {
        String url = armazenamentoImagemService.enviar(arquivo("foto.png", JPEG), ArmazenamentoImagemService.PASTA_USUARIOS);

        ArgumentCaptor<PutObjectRequest> captor = ArgumentCaptor.forClass(PutObjectRequest.class);
        verify(s3Client).putObject(captor.capture(), any(RequestBody.class));
        PutObjectRequest requisicao = captor.getValue();
        assertThat(requisicao.bucket()).isEqualTo("chamaaqui");
        assertThat(requisicao.contentType()).isEqualTo("image/jpeg");
        assertThat(requisicao.key()).startsWith("usuarios/").endsWith(".jpg");
        assertThat(url).isEqualTo(URL_PUBLICA + "/" + requisicao.key());
    }

    @Test
    void deveAceitarPngEWebp() {
        byte[] webp = "RIFF\0\0\0\0WEBPVP8 ".getBytes(StandardCharsets.US_ASCII);

        assertThat(armazenamentoImagemService.enviar(arquivo("a.png", PNG), "prestadores")).endsWith(".png");
        assertThat(armazenamentoImagemService.enviar(arquivo("b.webp", webp), "prestadores")).endsWith(".webp");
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
        verifyNoInteractions(s3Client);
    }

    @Test
    void deveFalharComMensagemClaraQuandoNaoConfigurado() {
        ArmazenamentoImagemService semConfiguracao =
                new ArmazenamentoImagemService(s3Client, new R2Properties("", "", "", "", ""));

        assertThatThrownBy(() -> semConfiguracao.enviar(arquivo("foto.jpg", JPEG), "usuarios"))
                .isInstanceOf(ArmazenamentoIndisponivelException.class)
                .hasMessage("O armazenamento de imagens não está configurado.");
        verifyNoInteractions(s3Client);
    }

    @Test
    void deveConverterFalhaDoR2EmArmazenamentoIndisponivel() {
        when(s3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
                .thenThrow(SdkClientException.create("sem conexão"));

        assertThatThrownBy(() -> armazenamentoImagemService.enviar(arquivo("foto.jpg", JPEG), "usuarios"))
                .isInstanceOf(ArmazenamentoIndisponivelException.class);
    }

    @Test
    void deveRemoverSomenteImagensDoProprioBucket() {
        armazenamentoImagemService.remover(URL_PUBLICA + "/usuarios/foto.jpg");
        armazenamentoImagemService.remover("https://outro-site.com/usuarios/foto.jpg");
        armazenamentoImagemService.remover(null);

        ArgumentCaptor<DeleteObjectRequest> captor = ArgumentCaptor.forClass(DeleteObjectRequest.class);
        verify(s3Client).deleteObject(captor.capture());
        assertThat(captor.getValue().bucket()).isEqualTo("chamaaqui");
        assertThat(captor.getValue().key()).isEqualTo("usuarios/foto.jpg");
    }

    @Test
    void naoDeveFalharQuandoRemocaoNoR2Falhar() {
        when(s3Client.deleteObject(any(DeleteObjectRequest.class))).thenThrow(SdkClientException.create("sem conexão"));

        armazenamentoImagemService.remover(URL_PUBLICA + "/usuarios/foto.jpg");

        verify(s3Client).deleteObject(any(DeleteObjectRequest.class));
    }

    private MockMultipartFile arquivo(String nome, byte[] conteudo) {
        return new MockMultipartFile("arquivo", nome, "image/jpeg", conteudo);
    }
}
