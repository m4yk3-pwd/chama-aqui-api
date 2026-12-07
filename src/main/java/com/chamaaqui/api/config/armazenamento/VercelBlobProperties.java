package com.chamaaqui.api.config.armazenamento;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "api.armazenamento.vercel-blob")
public record VercelBlobProperties(
        String token,
        String urlApi
) {

    private static final String URL_API_PADRAO = "https://vercel.com/api/blob";

    public VercelBlobProperties {
        if (urlApi == null || urlApi.isBlank()) {
            urlApi = URL_API_PADRAO;
        }
    }

    public boolean configurado() {
        return token != null && !token.isBlank() && !idStore().isEmpty();
    }

    public String idStore() {
        if (token == null) {
            return "";
        }
        String[] partes = token.trim().split("_");
        if (partes.length < 4) {
            return "";
        }
        return partes[3];
    }
}
