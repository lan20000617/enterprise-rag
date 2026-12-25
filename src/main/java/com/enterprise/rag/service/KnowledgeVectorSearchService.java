package com.enterprise.rag.service;

import com.enterprise.rag.dto.KnowledgeChunkSearchResult;
import com.enterprise.rag.entity.KnowledgeChunk;
import com.enterprise.rag.mapper.KnowledgeChunkMapper;
import com.enterprise.rag.service.embedding.EmbeddingService;
import com.enterprise.rag.util.CosineSimilarityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 知识库向量检索服务。
 */
@Service
@RequiredArgsConstructor
public class KnowledgeVectorSearchService {

    private final KnowledgeChunkMapper knowledgeChunkMapper;
    private final EmbeddingService embeddingService;
    private final ObjectMapper objectMapper;

    /**
     * 在指定知识库中检索与查询内容最相似的知识切片。
     *
     * @param knowledgeBaseId 知识库 ID
     * @param query           用户问题
     * @param topK            返回的最相似知识切片数量，必须大于 0
     * @return 按相似度从高到低排序的检索结果，最多返回 topK 条
     */
    public List<KnowledgeChunkSearchResult> search(Long knowledgeBaseId, String query, int topK) {
        if (knowledgeBaseId == null) {
            throw new IllegalArgumentException("知识库ID不能为空");
        }
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("查询内容不能为空");
        }
        if (topK <= 0) {
            throw new IllegalArgumentException("topK 必须大于 0");
        }

        List<Double> queryVector = embeddingService.embed(query);
        if (queryVector == null || queryVector.isEmpty()) {
            throw new IllegalStateException("查询内容向量生成失败");
        }

        List<KnowledgeChunk> chunks = knowledgeChunkMapper.selectByKnowledgeId(knowledgeBaseId);
        if (chunks == null || chunks.isEmpty()) {
            return Collections.emptyList();
        }

        List<KnowledgeChunkSearchResult> results = chunks.stream()
                .map(chunk -> toSearchResult(chunk, queryVector))
                .sorted(Comparator.comparing(KnowledgeChunkSearchResult::getSimilarity).reversed())
                .limit(topK)
                .toList();
        return results;
    }

    private KnowledgeChunkSearchResult toSearchResult(KnowledgeChunk chunk, List<Double> queryVector) {
        List<Double> chunkVector = parseEmbedding(chunk);


        double similarity = CosineSimilarityUtils.cosineSimilarity(queryVector, chunkVector);
        KnowledgeChunkSearchResult result = new KnowledgeChunkSearchResult();
        result.setChunkId(chunk.getId());
        result.setDocumentId(chunk.getDocumentId());
        result.setContent(chunk.getContent());
        result.setSimilarity(similarity);
        return result;
    }

    private List<Double> parseEmbedding(KnowledgeChunk chunk) {
        String embedding = chunk.getEmbedding();
        if (embedding == null || embedding.isBlank()) {
            throw new IllegalStateException("切片向量为空: chunkId=" + chunk.getId());
        }
        List<Double> vector;
        try {
            vector = objectMapper.readValue(embedding, new TypeReference<List<Double>>() {
            });
        } catch (JacksonException ex) {
            throw new IllegalStateException("解析切片向量JSON失败: chunkId=" + chunk.getId(), ex);
        }
        if (vector == null || vector.isEmpty()) {
            throw new IllegalStateException("切片向量为空: chunkId=" + chunk.getId());
        }
        return vector;
    }
}
