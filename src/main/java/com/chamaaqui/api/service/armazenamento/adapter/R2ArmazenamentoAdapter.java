package com.chamaaqui.api.service.armazenamento.adapter;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import com.chamaaqui.api.config.armazenamento.R2Properties;
import com.chamaaqui.api.config.exception.ArmazenamentoIndisponivelException;

import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Component
@ConditionalOnProperty(name = "api.armazenamento.provedor", havingValue = "r2")
public class R2ArmazenamentoAdapter implements ArmazenamentoAdapter {

    private final S3Client s3Client;
    private final R2Properties r2Properties;

    public R2ArmazenamentoAdapter(@Lazy S3Client s3Client, R2Properties r2Properties) {
        this.s3Client = s3Client;
        this.r2Properties = r2Properties;
    }

    @Override
    public boolean configurado() {
        return r2Properties.configurado();
    }

    @Override
    public String enviar(String caminho, byte[] conteudo, String contentType) {
        PutObjectRequest requisicao = PutObjectRequest.builder()
                .bucket(r2Properties.bucket())
                .key(caminho)
                .contentType(contentType)
                .build();
        try {
            s3Client.putObject(requisicao, RequestBody.fromBytes(conteudo));
        } catch (SdkException ex) {
            throw new ArmazenamentoIndisponivelException("Falha ao enviar o arquivo ao R2.", ex);
        }
        return r2Properties.urlBase() + "/" + caminho;
    }

    @Override
    public boolean armazenadoAqui(String url) {
        return url.startsWith(r2Properties.urlBase() + "/");
    }

    @Override
    public void remover(String url) {
        String chave = url.substring(r2Properties.urlBase().length() + 1);
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder().bucket(r2Properties.bucket()).key(chave).build());
        } catch (SdkException ex) {
            throw new ArmazenamentoIndisponivelException("Falha ao remover o arquivo do R2.", ex);
        }
    }
}
