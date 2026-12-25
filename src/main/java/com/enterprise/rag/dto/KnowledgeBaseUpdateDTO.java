package com.enterprise.rag.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class KnowledgeBaseUpdateDTO {

    @Pattern(regexp = ".*\\S.*", message = "知识库名称不能为空白字符")
    @Size(max = 100, message = "知识库名称长度不能超过100个字符")
    private String name;

    @Size(max = 500, message = "知识库描述长度不能超过500个字符")
    private String description;

    @Min(value = 1, message = "创建人ID必须大于0")
    private Long createdBy;
}
