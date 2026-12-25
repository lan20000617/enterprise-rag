package com.enterprise.rag.dto.chat;

/**
 * Ollama Chat 消息。
 */
public class OllamaChatMessage {

    /**
     * 消息角色，例如 user。
     */
    private String role;

    /**
     * 消息内容。
     */
    private String content;

    public OllamaChatMessage() {
    }

    public OllamaChatMessage(String role, String content) {
        this.role = role;
        this.content = content;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
