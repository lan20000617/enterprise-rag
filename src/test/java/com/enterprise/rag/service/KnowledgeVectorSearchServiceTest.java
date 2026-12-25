package com.enterprise.rag.service;

import com.enterprise.rag.dto.KnowledgeChunkSearchResult;
import com.enterprise.rag.entity.KnowledgeChunk;
import com.enterprise.rag.mapper.KnowledgeChunkMapper;
import com.enterprise.rag.service.embedding.EmbeddingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KnowledgeVectorSearchServiceTest {

    private static final Long KNOWLEDGE_BASE_ID = 1L;
    private static final String QUERY = "企业知识库如何检索？";
    private static final List<Double> QUERY_VECTOR = List.of(1.0, 0.0, 0.0);

    @Mock
    private KnowledgeChunkMapper knowledgeChunkMapper;

    @Mock
    private EmbeddingService embeddingService;

    private KnowledgeVectorSearchService searchService;

    @BeforeEach
    void setUp() {
        searchService = new KnowledgeVectorSearchService(
                knowledgeChunkMapper, embeddingService, new ObjectMapper());
    }

    @Test
    void searchShouldSortBySimilarityDescendingAndReturnTopK() {
        when(embeddingService.embed(QUERY)).thenReturn(QUERY_VECTOR);
        when(knowledgeChunkMapper.selectByKnowledgeId(KNOWLEDGE_BASE_ID)).thenReturn(List.of(
                chunk(1L, 10L, "低相似内容", "[0.0, 1.0, 0.0]"),
                chunk(2L, 11L, "完全相同内容", "[1.0, 0.0, 0.0]"),
                chunk(3L, 12L, "部分相似内容", "[1.0, 1.0, 0.0]")
        ));

        List<KnowledgeChunkSearchResult> results = searchService.search(KNOWLEDGE_BASE_ID, QUERY, 2);

        verify(embeddingService).embed(QUERY);
        verify(knowledgeChunkMapper).selectByKnowledgeId(KNOWLEDGE_BASE_ID);
        assertEquals(2, results.size());

        KnowledgeChunkSearchResult first = results.get(0);
        assertEquals(2L, first.getChunkId());
        assertEquals(11L, first.getDocumentId());
        assertEquals("完全相同内容", first.getContent());
        assertEquals(1.0, first.getSimilarity(), 1e-9);

        KnowledgeChunkSearchResult second = results.get(1);
        assertEquals(3L, second.getChunkId());
        assertEquals(12L, second.getDocumentId());
        assertEquals("部分相似内容", second.getContent());
        assertEquals(Math.sqrt(0.5), second.getSimilarity(), 1e-9);
    }

    @Test
    void searchShouldReturnEmptyListWhenNoChunksFound() {
        when(embeddingService.embed(QUERY)).thenReturn(QUERY_VECTOR);
        when(knowledgeChunkMapper.selectByKnowledgeId(KNOWLEDGE_BASE_ID)).thenReturn(List.of());

        List<KnowledgeChunkSearchResult> results = searchService.search(KNOWLEDGE_BASE_ID, QUERY, 3);

        verify(embeddingService).embed(QUERY);
        verify(knowledgeChunkMapper).selectByKnowledgeId(KNOWLEDGE_BASE_ID);
        assertTrue(results.isEmpty());
    }

    @Test
    void searchShouldRejectNullQuery() {
        assertThrows(IllegalArgumentException.class,
                () -> searchService.search(KNOWLEDGE_BASE_ID, null, 2));
        verifyNoInteractions(embeddingService, knowledgeChunkMapper);
    }

    @Test
    void searchShouldRejectBlankQuery() {
        assertThrows(IllegalArgumentException.class,
                () -> searchService.search(KNOWLEDGE_BASE_ID, "   ", 2));
        verifyNoInteractions(embeddingService, knowledgeChunkMapper);
    }

    @Test
    void searchShouldRejectZeroTopK() {
        assertThrows(IllegalArgumentException.class,
                () -> searchService.search(KNOWLEDGE_BASE_ID, QUERY, 0));
        verifyNoInteractions(embeddingService, knowledgeChunkMapper);
    }

    @Test
    void searchShouldRejectNegativeTopK() {
        assertThrows(IllegalArgumentException.class,
                () -> searchService.search(KNOWLEDGE_BASE_ID, QUERY, -1));
        verifyNoInteractions(embeddingService, knowledgeChunkMapper);
    }

    private KnowledgeChunk chunk(Long id, Long documentId, String content, String embedding) {
        KnowledgeChunk chunk = new KnowledgeChunk();
        chunk.setId(id);
        chunk.setDocumentId(documentId);
        chunk.setContent(content);
        chunk.setEmbedding(embedding);
        return chunk;
    }
}
