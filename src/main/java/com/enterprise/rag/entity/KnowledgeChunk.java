package com.enterprise.rag.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class KnowledgeChunk {

    private Long id;

    private Long documentId;

    private Integer chunkIndex;

    private String content;

    private Integer tokenCount;

    private String embedding;

    private LocalDateTime createdAt;
}
