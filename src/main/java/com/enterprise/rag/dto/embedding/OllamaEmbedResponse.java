package com.enterprise.rag.dto.embedding;

import java.util.List;

/**
 * Ollama Embedding 响应参数。
 */
public class OllamaEmbedResponse {

    /**
     * 使用的 Embedding 模型名称。
     */
    private String model;

    /**
     * 返回的文本向量。
     */
    private List<List<Double>> embeddings;

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public List<List<Double>> getEmbeddings() {
        return embeddings;
    }

    public void setEmbeddings(List<List<Double>> embeddings) {
        this.embeddings = embeddings;
    }
}
