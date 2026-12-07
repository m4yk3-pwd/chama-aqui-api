package com.chamaaqui.api.service.armazenamento;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.chamaaqui.api.config.exception.ArmazenamentoIndisponivelException;
import com.chamaaqui.api.config.exception.ValidacaoException;
import com.chamaaqui.api.service.armazenamento.adapter.ArmazenamentoAdapter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ArmazenamentoImagemService {

    public static final String PASTA_USUARIOS = "usuarios";
    public static final String PASTA_PRESTADORES = "prestadores";

    private static final byte[] ASSINATURA_JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] ASSINATURA_PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};
    private static final byte[] ASSINATURA_RIFF = "RIFF".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] ASSINATURA_WEBP = "WEBP".getBytes(StandardCharsets.US_ASCII);

    private final ArmazenamentoAdapter armazenamentoAdapter;

    public String enviar(MultipartFile arquivo, String pasta) {
        byte[] conteudo = lerConteudo(arquivo);
        TipoImagem tipo = identificarTipo(conteudo);
        validarConfiguracao();

        String caminho = pasta + "/" + UUID.randomUUID() + "." + tipo.extensao;
        try {
            return armazenamentoAdapter.enviar(caminho, conteudo, tipo.contentType);
        } catch (ArmazenamentoIndisponivelException ex) {
            log.error("Falha ao enviar a imagem {} ao armazenamento.", caminho, ex);
            throw new ArmazenamentoIndisponivelException("Não foi possível salvar a imagem. Tente novamente mais tarde.");
        }
    }

    public void remover(String url) {
        if (url == null || !armazenamentoAdapter.configurado() || !armazenamentoAdapter.armazenadoAqui(url)) {
            return;
        }

        try {
            armazenamentoAdapter.remover(url);
        } catch (ArmazenamentoIndisponivelException ex) {
            log.warn("Não foi possível remover a imagem {} do armazenamento.", url, ex);
        }
    }

    private void validarConfiguracao() {
        if (!armazenamentoAdapter.configurado()) {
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
