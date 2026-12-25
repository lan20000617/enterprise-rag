package com.enterprise.rag.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class OllamaConfig {

    @Bean
    public RestClient ollamaRestClient(
            OllamaEmbeddingProperties properties) {


        return RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .build();
    }
}