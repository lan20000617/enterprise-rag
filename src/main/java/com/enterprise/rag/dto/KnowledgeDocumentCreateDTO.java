package com.enterprise.rag.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class KnowledgeDocumentCreateDTO {

    @NotNull(message = "知识库ID不能为空")
    @Min(value = 1, message = "知识库ID必须大于0")
    private Long knowledgeBaseId;

    @NotBlank(message = "文件名不能为空")
    @Size(max = 255, message = "文件名长度不能超过255个字符")
    private String fileName;

    @NotBlank(message = "文件路径不能为空")
    @Size(max = 500, message = "文件路径长度不能超过500个字符")
    private String filePath;

    @NotNull(message = "文件大小不能为空")
    @Min(value = 0, message = "文件大小不能为负数")
    private Long fileSize;

    @Size(max = 50, message = "文件类型长度不能超过50个字符")
    private String fileType;

    @NotBlank(message = "文件哈希不能为空")
    @Size(max = 64, message = "文件哈希长度不能超过64个字符")
    private String fileHash;

    @Min(value = 0, message = "切片数量不能为负数")
    private Integer chunkCount;

    @Size(max = 30, message = "文档状态长度不能超过30个字符")
    private String status;

    private String errorMessage;

    @Min(value = 1, message = "上传人ID必须大于0")
    private Long createdBy;
}
