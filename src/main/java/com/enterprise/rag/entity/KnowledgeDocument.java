package com.enterprise.rag.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class KnowledgeDocument {

    private Long id;

    private Long knowledgeBaseId;

    private String fileName;

    private String filePath;

    private Long fileSize;

    private String fileType;

    private String fileHash;

    private Integer chunkCount;

    private String status;

    private String errorMessage;

    private Long createdBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
