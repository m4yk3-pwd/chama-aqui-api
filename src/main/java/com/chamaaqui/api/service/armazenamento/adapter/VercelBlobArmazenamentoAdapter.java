package com.chamaaqui.api.service.armazenamento.adapter;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.chamaaqui.api.config.armazenamento.VercelBlobProperties;
import com.chamaaqui.api.config.exception.ArmazenamentoIndisponivelException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Component
@ConditionalOnProperty(name = "api.armazenamento.provedor", havingValue = "vercel-blob", matchIfMissing = true)
public class VercelBlobArmazenamentoAdapter implements ArmazenamentoAdapter {

    private static final String VERSAO_API = "13";
    private static final String SUFIXO_HOST_PUBLICO = ".public.blob.vercel-storage.com";

    private final RestClient restClient;
    private final VercelBlobProperties vercelBlobProperties;

    public VercelBlobArmazenamentoAdapter(@Qualifier("vercelBlobRestClient") RestClient restClient,
                                          VercelBlobProperties vercelBlobProperties) {
        this.restClient = restClient;
        this.vercelBlobProperties = vercelBlobProperties;
    }

    @Override
    public boolean configurado() {
        return vercelBlobProperties.configurado();
    }

    @Override
    public String enviar(String caminho, byte[] conteudo, String contentType) {
        try {
            RespostaEnvio resposta = restClient.put()
                    .uri(uri -> uri.path("/").queryParam("pathname", "{caminho}").build(caminho))
                    .headers(this::adicionarCabecalhosPadrao)
                    .header("x-vercel-blob-access", "public")
                    .header("x-content-type", contentType)
                    .header("x-add-random-suffix", "0")
                    .body(conteudo)
                    .retrieve()
                    .body(RespostaEnvio.class);
            if (resposta == null || resposta.url() == null) {
                throw new ArmazenamentoIndisponivelException("O Vercel Blob não retornou a URL do arquivo.");
            }
            return resposta.url();
        } catch (RestClientException ex) {
            throw new ArmazenamentoIndisponivelException("Falha ao enviar o arquivo ao Vercel Blob.", ex);
        }
    }

    @Override
    public boolean armazenadoAqui(String url) {
        try {
            String host = URI.create(url).getHost();
            return host != null && host.equalsIgnoreCase(vercelBlobProperties.idStore() + SUFIXO_HOST_PUBLICO);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    @Override
    public void remover(String url) {
        try {
            restClient.post()
                    .uri("/delete")
                    .headers(this::adicionarCabecalhosPadrao)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("urls", List.of(url)))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException ex) {
            throw new ArmazenamentoIndisponivelException("Falha ao remover o arquivo do Vercel Blob.", ex);
        }
    }

    private void adicionarCabecalhosPadrao(HttpHeaders cabecalhos) {
        cabecalhos.setBearerAuth(vercelBlobProperties.token().trim());
        cabecalhos.set("x-api-version", VERSAO_API);
        cabecalhos.set("x-vercel-blob-store-id", vercelBlobProperties.idStore());
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record RespostaEnvio(String url) {
    }
}
