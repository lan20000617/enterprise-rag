package com.enterprise.rag.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * RAG 问答请求参数。
 */
@Data
public class RagChatRequest {

    /**
     * 知识库 ID。
     */
    private Long knowledgeBaseId;

    /**
     * 用户问题。
     */
    @NotBlank(message = "问题不能为空")
    private String question;
}
