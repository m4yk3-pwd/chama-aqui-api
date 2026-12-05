package com.chamaaqui.api.config.armazenamento;

import java.net.URI;
import java.util.stream.Stream;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "api.armazenamento.r2")
public record R2Properties(
        String accountId,
        String accessKey,
        String secretKey,
        String bucket,
        String urlPublica
) {

    public boolean configurado() {
        return Stream.of(accountId, accessKey, secretKey, bucket, urlPublica)
                .allMatch(valor -> valor != null && !valor.isBlank());
    }

    public URI endpoint() {
        return URI.create("https://" + accountId.trim() + ".r2.cloudflarestorage.com");
    }

    public String urlBase() {
        String url = urlPublica.trim();
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
