package com.enterprise.rag.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class KnowledgeChunkCreateDTO {

    @NotNull(message = "文档ID不能为空")
    @Min(value = 1, message = "文档ID必须大于0")
    private Long documentId;

    @NotNull(message = "切片序号不能为空")
    @Min(value = 0, message = "切片序号不能为负数")
    private Integer chunkIndex;

    @NotBlank(message = "切片内容不能为空")
    private String content;

    @Min(value = 0, message = "Token数量不能为负数")
    private Integer tokenCount;

    private String embedding;
}
