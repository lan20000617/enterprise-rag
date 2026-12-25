package com.enterprise.rag.dto.chat;

/**
 * Ollama Chat 响应参数。
 */
public class OllamaChatResponse {

    /**
     * 使用的 Chat 模型名称。
     */
    private String model;

    /**
     * 模型返回的消息。
     */
    private OllamaChatMessage message;

    /**
     * 是否生成完成。
     */
    private boolean done;

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public OllamaChatMessage getMessage() {
        return message;
    }

    public void setMessage(OllamaChatMessage message) {
        this.message = message;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }
}
