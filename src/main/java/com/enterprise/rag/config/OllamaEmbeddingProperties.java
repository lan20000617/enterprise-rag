package com.enterprise.rag.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ollama.embedding")
public class OllamaEmbeddingProperties {

    /**
     * Ollama 服务地址
     */
    private String baseUrl;
    /**
     * Embedding 模型名称
     */
    private String model;

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }
}
