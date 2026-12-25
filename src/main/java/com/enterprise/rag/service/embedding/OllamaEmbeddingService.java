package com.enterprise.rag.service.embedding;

import com.enterprise.rag.config.OllamaEmbeddingProperties;
import com.enterprise.rag.dto.embedding.OllamaEmbedRequest;
import com.enterprise.rag.dto.embedding.OllamaEmbedResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class OllamaEmbeddingService implements EmbeddingService {

    private final RestClient ollamaRestClient;

    private final OllamaEmbeddingProperties properties;

    public OllamaEmbeddingService(
            RestClient ollamaRestClient,
            OllamaEmbeddingProperties properties) {
        this.ollamaRestClient = ollamaRestClient;
        this.properties = properties;
    }

    @Override
    public List<Double> embed(String text) {
        OllamaEmbedRequest request = new OllamaEmbedRequest();
        request.setModel(properties.getModel());
        request.setInput(text);
        // 调用 Ollama 接口，获取响应
        OllamaEmbedResponse response = ollamaRestClient.post().uri("/api/embed")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(OllamaEmbedResponse.class);
        if (response == null
                || response.getEmbeddings() == null
                || response.getEmbeddings().isEmpty()) {
            throw new IllegalStateException("Ollama 未返回有效的 Embedding 向量");
        }

        return response.getEmbeddings().get(0);


    }
}