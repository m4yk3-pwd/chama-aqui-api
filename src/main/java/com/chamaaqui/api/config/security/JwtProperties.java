package com.chamaaqui.api.config.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "api.security.jwt")
public record JwtProperties(
        String secret,
        String issuer,
        long accessExpiracaoMinutos,
        long refreshExpiracaoDias
) {
}
