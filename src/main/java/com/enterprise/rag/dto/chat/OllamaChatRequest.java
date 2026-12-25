package com.enterprise.rag.dto.chat;

import java.util.List;

/**
 * Ollama Chat 请求参数。
 */
public class OllamaChatRequest {

    /**
     * Chat 模型名称。
     */
    private String model;

    /**
     * 对话消息列表。
     */
    private List<OllamaChatMessage> messages;

    /**
     * 是否使用流式响应。
     */
    private boolean stream;

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public List<OllamaChatMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<OllamaChatMessage> messages) {
        this.messages = messages;
    }

    public boolean isStream() {
        return stream;
    }

    public void setStream(boolean stream) {
        this.stream = stream;
    }
}
