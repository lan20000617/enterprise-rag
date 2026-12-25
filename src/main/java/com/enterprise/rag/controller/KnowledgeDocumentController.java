package com.enterprise.rag.controller;

import com.enterprise.rag.dto.KnowledgeDocumentCreateDTO;
import com.enterprise.rag.dto.KnowledgeDocumentUpdateDTO;
import com.enterprise.rag.entity.KnowledgeDocument;
import com.enterprise.rag.service.KnowledgeDocumentService;
import com.enterprise.rag.vo.KnowledgeDocumentStatusVO;
import com.enterprise.rag.vo.KnowledgeDocumentVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/knowledge-documents")
@RequiredArgsConstructor
public class KnowledgeDocumentController {

    private final KnowledgeDocumentService knowledgeDocumentService;

    @PostMapping
    public Map<String, Object> create(@Valid @RequestBody KnowledgeDocumentCreateDTO dto) {
        KnowledgeDocument document = new KnowledgeDocument();
        document.setKnowledgeBaseId(dto.getKnowledgeBaseId());
        document.setFileName(dto.getFileName());
        document.setFilePath(dto.getFilePath());
        document.setFileSize(dto.getFileSize());
        document.setFileType(dto.getFileType());
        document.setFileHash(dto.getFileHash());
        document.setChunkCount(dto.getChunkCount());
        document.setStatus(dto.getStatus());
        document.setErrorMessage(dto.getErrorMessage());
        document.setCreatedBy(dto.getCreatedBy());
        return success("文档记录创建成功",
                KnowledgeDocumentVO.from(knowledgeDocumentService.create(document)));
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> upload(@RequestParam Long knowledgeBaseId,
                                      @RequestParam("file") MultipartFile file,
                                      @RequestParam(required = false) Long createdBy) {
        KnowledgeDocument document = knowledgeDocumentService.upload(knowledgeBaseId, file, createdBy);
        String message = "FAILED".equals(document.getStatus())
                ? "文档上传成功，但解析失败"
                : "文档上传并处理成功";
        return success(message, KnowledgeDocumentVO.from(document));
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        return success("查询成功",
                KnowledgeDocumentVO.from(knowledgeDocumentService.getById(id)));
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable Long id,
                                      @Valid @RequestBody KnowledgeDocumentUpdateDTO dto) {
        KnowledgeDocument document = new KnowledgeDocument();
        document.setId(id);
        document.setKnowledgeBaseId(dto.getKnowledgeBaseId());
        document.setFileName(dto.getFileName());
        document.setFilePath(dto.getFilePath());
        document.setFileSize(dto.getFileSize());
        document.setFileType(dto.getFileType());
        document.setFileHash(dto.getFileHash());
        document.setChunkCount(dto.getChunkCount());
        document.setStatus(dto.getStatus());
        document.setErrorMessage(dto.getErrorMessage());
        document.setCreatedBy(dto.getCreatedBy());
        return success("文档更新成功",
                KnowledgeDocumentVO.from(knowledgeDocumentService.update(document)));
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        knowledgeDocumentService.delete(id);
        return success("文档删除成功", null);
    }

    @GetMapping
    public Map<String, Object> list(@RequestParam Long knowledgeBaseId) {
        List<KnowledgeDocumentVO> documents = knowledgeDocumentService
                .getByKnowledgeBaseId(knowledgeBaseId).stream()
                .map(KnowledgeDocumentVO::from)
                .toList();
        return success("查询成功", documents);
    }

    @GetMapping("/{id}/status")
    public Map<String, Object> getStatus(@PathVariable Long id) {
        return success("查询成功",
                KnowledgeDocumentStatusVO.from(knowledgeDocumentService.getById(id)));
    }

    @GetMapping("/by-hash")
    public Map<String, Object> getByFileHash(@RequestParam Long knowledgeBaseId,
                                             @RequestParam String fileHash) {
        return success("查询成功", KnowledgeDocumentVO.from(
                knowledgeDocumentService.getByFileHash(knowledgeBaseId, fileHash)));
    }

    private Map<String, Object> success(String message, Object data) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("code", 200);
        result.put("message", message);
        result.put("data", data);
        return result;
    }
}
