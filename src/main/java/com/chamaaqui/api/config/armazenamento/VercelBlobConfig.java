package com.chamaaqui.api.config.armazenamento;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@ConditionalOnProperty(name = "api.armazenamento.provedor", havingValue = "vercel-blob", matchIfMissing = true)
@EnableConfigurationProperties(VercelBlobProperties.class)
public class VercelBlobConfig {

    @Bean
    public RestClient vercelBlobRestClient(VercelBlobProperties vercelBlobProperties) {
        return RestClient.builder()
                .baseUrl(vercelBlobProperties.urlApi())
                .build();
    }
}
