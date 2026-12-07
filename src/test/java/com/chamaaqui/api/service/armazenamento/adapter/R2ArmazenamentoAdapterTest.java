package com.chamaaqui.api.service.armazenamento.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.chamaaqui.api.config.armazenamento.R2Properties;
import com.chamaaqui.api.config.exception.ArmazenamentoIndisponivelException;

import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

class R2ArmazenamentoAdapterTest {

    private static final String URL_PUBLICA = "https://imagens.chamaaqui.com.br";
    private static final byte[] CONTEUDO = {1, 2, 3};

    private S3Client s3Client;
    private R2ArmazenamentoAdapter adapter;

    @BeforeEach
    void setUp() {
        s3Client = mock(S3Client.class);
        adapter = new R2ArmazenamentoAdapter(s3Client,
                new R2Properties("conta", "chave", "segredo", "chamaaqui", URL_PUBLICA + "/"));
    }

    @Test
    void deveEnviarAoBucketERetornarUrlPublica() {
        String url = adapter.enviar("usuarios/foto.jpg", CONTEUDO, "image/jpeg");

        ArgumentCaptor<PutObjectRequest> captor = ArgumentCaptor.forClass(PutObjectRequest.class);
        verify(s3Client).putObject(captor.capture(), any(RequestBody.class));
        assertThat(captor.getValue().bucket()).isEqualTo("chamaaqui");
        assertThat(captor.getValue().key()).isEqualTo("usuarios/foto.jpg");
        assertThat(captor.getValue().contentType()).isEqualTo("image/jpeg");
        assertThat(url).isEqualTo(URL_PUBLICA + "/usuarios/foto.jpg");
    }

    @Test
    void deveConverterFalhaDoR2EmArmazenamentoIndisponivel() {
        when(s3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
                .thenThrow(SdkClientException.create("sem conexão"));
        when(s3Client.deleteObject(any(DeleteObjectRequest.class))).thenThrow(SdkClientException.create("sem conexão"));

        assertThatThrownBy(() -> adapter.enviar("usuarios/foto.jpg", CONTEUDO, "image/jpeg"))
                .isInstanceOf(ArmazenamentoIndisponivelException.class);
        assertThatThrownBy(() -> adapter.remover(URL_PUBLICA + "/usuarios/foto.jpg"))
                .isInstanceOf(ArmazenamentoIndisponivelException.class);
    }

    @Test
    void deveReconhecerSomenteUrlsDoProprioBucket() {
        assertThat(adapter.armazenadoAqui(URL_PUBLICA + "/usuarios/foto.jpg")).isTrue();
        assertThat(adapter.armazenadoAqui("https://outro-site.com/usuarios/foto.jpg")).isFalse();
    }

    @Test
    void deveRemoverPelaChaveExtraidaDaUrl() {
        adapter.remover(URL_PUBLICA + "/usuarios/foto.jpg");

        ArgumentCaptor<DeleteObjectRequest> captor = ArgumentCaptor.forClass(DeleteObjectRequest.class);
        verify(s3Client).deleteObject(captor.capture());
        assertThat(captor.getValue().bucket()).isEqualTo("chamaaqui");
        assertThat(captor.getValue().key()).isEqualTo("usuarios/foto.jpg");
    }

    @Test
    void deveIndicarSeEstaConfigurado() {
        R2ArmazenamentoAdapter semConfiguracao = new R2ArmazenamentoAdapter(s3Client, new R2Properties("", "", "", "", ""));

        assertThat(adapter.configurado()).isTrue();
        assertThat(semConfiguracao.configurado()).isFalse();
    }
}
