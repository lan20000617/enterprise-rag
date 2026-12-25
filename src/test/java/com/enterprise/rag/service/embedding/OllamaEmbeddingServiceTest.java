package com.enterprise.rag.service.embedding;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class OllamaEmbeddingServiceTest {

    @Autowired
    private EmbeddingService embeddingService;

    @Test
    void embedShouldReturn1024DimensionalVector() {
        List<Double> vector = embeddingService.embed("企业知识库用于存储和检索企业内部知识。");

        assertNotNull(vector);
        assertFalse(vector.isEmpty());

        System.out.println("向量维度: " + vector.size());
        System.out.println("向量前5个元素: " + vector.subList(0, Math.min(5, vector.size())));

        assertEquals(1024, vector.size());
    }
}
