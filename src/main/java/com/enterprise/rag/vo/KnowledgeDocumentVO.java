package com.enterprise.rag.vo;

import com.enterprise.rag.entity.KnowledgeDocument;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class KnowledgeDocumentVO {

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

    public static KnowledgeDocumentVO from(KnowledgeDocument document) {
        if (document == null) {
            return null;
        }
        KnowledgeDocumentVO vo = new KnowledgeDocumentVO();
        vo.setId(document.getId());
        vo.setKnowledgeBaseId(document.getKnowledgeBaseId());
        vo.setFileName(document.getFileName());
        vo.setFilePath(document.getFilePath());
        vo.setFileSize(document.getFileSize());
        vo.setFileType(document.getFileType());
        vo.setFileHash(document.getFileHash());
        vo.setChunkCount(document.getChunkCount());
        vo.setStatus(document.getStatus());
        vo.setErrorMessage(document.getErrorMessage());
        vo.setCreatedBy(document.getCreatedBy());
        vo.setCreatedAt(document.getCreatedAt());
        vo.setUpdatedAt(document.getUpdatedAt());
        return vo;
    }
}
