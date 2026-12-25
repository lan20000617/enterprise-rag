package com.enterprise.rag.service.chat;

import com.enterprise.rag.config.OllamaChatProperties;
import com.enterprise.rag.dto.chat.OllamaChatMessage;
import com.enterprise.rag.dto.chat.OllamaChatRequest;
import com.enterprise.rag.dto.chat.OllamaChatResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Consumer;

@Service
public class OllamaChatService implements ChatService {

    private final RestClient ollamaRestClient;

    private final OllamaChatProperties properties;

    private final ObjectMapper objectMapper;

    public OllamaChatService(
            RestClient ollamaRestClient,
            OllamaChatProperties properties,
            ObjectMapper objectMapper) {
        this.ollamaRestClient = ollamaRestClient;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    @Override
    public String chat(String systemPrompt, String userPrompt) {
        OllamaChatRequest request = new OllamaChatRequest();
        request.setModel(properties.getModel());
        request.setMessages(List.of(
                new OllamaChatMessage("system", systemPrompt),
                new OllamaChatMessage("user", userPrompt)));
        request.setStream(false);
        // 调用 Ollama 接口，获取响应
        OllamaChatResponse response = ollamaRestClient.post().uri("/api/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(OllamaChatResponse.class);
        if (response == null
                || response.getMessage() == null
                || response.getMessage().getContent() == null) {
            throw new IllegalStateException("Ollama 未返回有效的文本内容");
        }

        return response.getMessage().getContent();
    }

    @Override
    public void chatStream(String systemPrompt, String userPrompt, Consumer<String> onToken) {
        if (onToken == null) {
            throw new IllegalArgumentException("onToken 不能为空");
        }
        OllamaChatRequest request = new OllamaChatRequest();
        request.setModel(properties.getModel());
        request.setMessages(List.of(
                new OllamaChatMessage("system", systemPrompt),
                new OllamaChatMessage("user", userPrompt)));
        request.setStream(true);
        // 调用 Ollama 流式接口，逐行读取 NDJSON 响应
        try {
            ollamaRestClient.post().uri("/api/chat")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .exchange((req, response) -> {
                        if (!response.getStatusCode().is2xxSuccessful()) {
                            String errorBody = "";
                            InputStream errorStream = response.getBody();
                            if (errorStream != null) {
                                errorBody = new String(errorStream.readAllBytes(), StandardCharsets.UTF_8).trim();
                            }
                            String message = "Ollama 流式请求失败: HTTP "
                                    + response.getStatusCode().value();
                            if (!errorBody.isEmpty()) {
                                message += " - " + errorBody;
                            }
                            throw new IllegalStateException(message);
                        }

                        InputStream body = response.getBody();
                        if (body == null) {
                            throw new IllegalStateException("Ollama 未返回流式响应内容");
                        }

                        try (BufferedReader reader = new BufferedReader(
                                new InputStreamReader(body, StandardCharsets.UTF_8))) {
                            String line;
                            while ((line = reader.readLine()) != null) {
                                if (line.isBlank()) {
                                    continue;
                                }
                                OllamaChatResponse chunk;
                                try {
                                    chunk = objectMapper.readValue(line, OllamaChatResponse.class);
                                } catch (JacksonException ex) {
                                    throw new IllegalStateException("解析 Ollama 流式响应失败", ex);
                                }
                                if (chunk == null) {
                                    continue;
                                }
                                if (chunk.getMessage() != null
                                        && chunk.getMessage().getContent() != null
                                        && !chunk.getMessage().getContent().isEmpty()) {
                                    onToken.accept(chunk.getMessage().getContent());
                                }
                                if (chunk.isDone()) {
                                    break;
                                }
                            }
                        }
                        return null;
                    });
        } catch (ResourceAccessException ex) {
            throw new IllegalStateException("连接 Ollama 失败", ex);
        }
    }
}
