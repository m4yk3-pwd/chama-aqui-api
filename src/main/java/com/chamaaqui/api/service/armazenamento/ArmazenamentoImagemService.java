package com.chamaaqui.api.service.armazenamento;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.UUID;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.chamaaqui.api.config.armazenamento.R2Properties;
import com.chamaaqui.api.config.exception.ArmazenamentoIndisponivelException;
import com.chamaaqui.api.config.exception.ValidacaoException;

import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Slf4j
@Service
public class ArmazenamentoImagemService {

    public static final String PASTA_USUARIOS = "usuarios";
    public static final String PASTA_PRESTADORES = "prestadores";

    private static final byte[] ASSINATURA_JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] ASSINATURA_PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};
    private static final byte[] ASSINATURA_RIFF = "RIFF".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] ASSINATURA_WEBP = "WEBP".getBytes(StandardCharsets.US_ASCII);

    private final S3Client s3Client;
    private final R2Properties r2Properties;

    public ArmazenamentoImagemService(@Lazy S3Client s3Client, R2Properties r2Properties) {
        this.s3Client = s3Client;
        this.r2Properties = r2Properties;
    }

    public String enviar(MultipartFile arquivo, String pasta) {
        byte[] conteudo = lerConteudo(arquivo);
        TipoImagem tipo = identificarTipo(conteudo);
        validarConfiguracao();

        String chave = pasta + "/" + UUID.randomUUID() + "." + tipo.extensao;
        PutObjectRequest requisicao = PutObjectRequest.builder()
                .bucket(r2Properties.bucket())
                .key(chave)
                .contentType(tipo.contentType)
                .build();
        try {
            s3Client.putObject(requisicao, RequestBody.fromBytes(conteudo));
        } catch (SdkException ex) {
            log.error("Falha ao enviar a imagem {} ao armazenamento.", chave, ex);
            throw new ArmazenamentoIndisponivelException("Não foi possível salvar a imagem. Tente novamente mais tarde.");
        }
        return r2Properties.urlBase() + "/" + chave;
    }

    public void remover(String url) {
        if (url == null || !r2Properties.configurado() || !url.startsWith(r2Properties.urlBase() + "/")) {
            return;
        }

        String chave = url.substring(r2Properties.urlBase().length() + 1);
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder().bucket(r2Properties.bucket()).key(chave).build());
        } catch (SdkException ex) {
            log.warn("Não foi possível remover a imagem {} do armazenamento.", chave, ex);
        }
    }

    private void validarConfiguracao() {
        if (!r2Properties.configurado()) {
            throw new ArmazenamentoIndisponivelException("O armazenamento de imagens não está configurado.");
        }
    }

    private byte[] lerConteudo(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new ValidacaoException("Envie um arquivo de imagem.");
        }
        try {
            return arquivo.getBytes();
        } catch (IOException ex) {
            throw new ValidacaoException("Não foi possível ler o arquivo enviado.");
        }
    }

    private TipoImagem identificarTipo(byte[] conteudo) {
        if (comecaCom(conteudo, ASSINATURA_JPEG, 0)) {
            return TipoImagem.JPEG;
        }
        if (comecaCom(conteudo, ASSINATURA_PNG, 0)) {
            return TipoImagem.PNG;
        }
        if (comecaCom(conteudo, ASSINATURA_RIFF, 0) && comecaCom(conteudo, ASSINATURA_WEBP, 8)) {
            return TipoImagem.WEBP;
        }
        throw new ValidacaoException("Formato de imagem não suportado. Envie um arquivo JPEG, PNG ou WebP.");
    }

    private boolean comecaCom(byte[] conteudo, byte[] assinatura, int posicao) {
        return conteudo.length >= posicao + assinatura.length
                && Arrays.equals(conteudo, posicao, posicao + assinatura.length, assinatura, 0, assinatura.length);
    }

    private enum TipoImagem {
        JPEG("jpg", "image/jpeg"),
        PNG("png", "image/png"),
        WEBP("webp", "image/webp");

        private final String extensao;
        private final String contentType;

        TipoImagem(String extensao, String contentType) {
            this.extensao = extensao;
            this.contentType = contentType;
        }
    }
}
