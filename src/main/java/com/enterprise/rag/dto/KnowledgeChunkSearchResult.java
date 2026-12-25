package com.enterprise.rag.dto;

import lombok.Data;

/**
 * 知识切片向量检索结果。
 */
@Data
public class KnowledgeChunkSearchResult {

    /**
     * 知识切片 ID。
     */
    private Long chunkId;

    /**
     * 所属文档 ID。
     */
    private Long documentId;

    /**
     * 知识切片文本内容。
     */
    private String content;

    /**
     * 与用户问题向量的余弦相似度。
     */
    private Double similarity;
}
