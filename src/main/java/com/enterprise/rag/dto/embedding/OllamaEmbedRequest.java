package com.enterprise.rag.dto.embedding;

/**
 * Ollama Embedding 请求参数。
 */
public class OllamaEmbedRequest {

    /**
     * Embedding 模型名称。
     */
    private String model;

    /**
     * 需要生成向量的文本。
     */
    private String input;

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getInput() {
        return input;
    }

    public void setInput(String input) {
        this.input = input;
    }
}
