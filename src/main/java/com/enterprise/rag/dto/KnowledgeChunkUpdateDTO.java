package com.enterprise.rag.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class KnowledgeChunkUpdateDTO {

    @Min(value = 0, message = "切片序号不能为负数")
    private Integer chunkIndex;

    @Pattern(regexp = ".*\\S.*", message = "切片内容不能为空白字符")
    private String content;

    @Min(value = 0, message = "Token数量不能为负数")
    private Integer tokenCount;

    private String embedding;
}
