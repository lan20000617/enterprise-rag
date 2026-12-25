package com.enterprise.rag.vo;

import com.enterprise.rag.entity.KnowledgeChunk;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class KnowledgeChunkVO {

    private Long id;

    private Long documentId;

    private Integer chunkIndex;

    private String content;

    private Integer tokenCount;

    private String embedding;

    private LocalDateTime createdAt;

    public static KnowledgeChunkVO from(KnowledgeChunk chunk) {
        if (chunk == null) {
            return null;
        }
        KnowledgeChunkVO vo = new KnowledgeChunkVO();
        vo.setId(chunk.getId());
        vo.setDocumentId(chunk.getDocumentId());
        vo.setChunkIndex(chunk.getChunkIndex());
        vo.setContent(chunk.getContent());
        vo.setTokenCount(chunk.getTokenCount());
        vo.setEmbedding(chunk.getEmbedding());
        vo.setCreatedAt(chunk.getCreatedAt());
        return vo;
    }
}
