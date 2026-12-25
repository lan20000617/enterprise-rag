package com.enterprise.rag.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class KnowledgeDocumentUpdateDTO {

    @Min(value = 1, message = "知识库ID必须大于0")
    private Long knowledgeBaseId;

    @Pattern(regexp = ".*\\S.*", message = "文件名不能为空白字符")
    @Size(max = 255, message = "文件名长度不能超过255个字符")
    private String fileName;

    @Pattern(regexp = ".*\\S.*", message = "文件路径不能为空白字符")
    @Size(max = 500, message = "文件路径长度不能超过500个字符")
    private String filePath;

    @Min(value = 0, message = "文件大小不能为负数")
    private Long fileSize;

    @Size(max = 50, message = "文件类型长度不能超过50个字符")
    private String fileType;

    @Pattern(regexp = ".*\\S.*", message = "文件哈希不能为空白字符")
    @Size(max = 64, message = "文件哈希长度不能超过64个字符")
    private String fileHash;

    @Min(value = 0, message = "切片数量不能为负数")
    private Integer chunkCount;

    @Pattern(regexp = ".*\\S.*", message = "文档状态不能为空白字符")
    @Size(max = 30, message = "文档状态长度不能超过30个字符")
    private String status;

    private String errorMessage;

    @Min(value = 1, message = "上传人ID必须大于0")
    private Long createdBy;
}
