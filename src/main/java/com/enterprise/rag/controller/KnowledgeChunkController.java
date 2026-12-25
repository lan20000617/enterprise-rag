package com.enterprise.rag.controller;

import com.enterprise.rag.dto.KnowledgeChunkCreateDTO;
import com.enterprise.rag.dto.KnowledgeChunkUpdateDTO;
import com.enterprise.rag.entity.KnowledgeChunk;
import com.enterprise.rag.service.KnowledgeChunkService;
import com.enterprise.rag.vo.KnowledgeChunkVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class KnowledgeChunkController {

    private final KnowledgeChunkService knowledgeChunkService;

    @PostMapping("/knowledge-chunks")
    public Map<String, Object> create(@Valid @RequestBody KnowledgeChunkCreateDTO dto) {
        KnowledgeChunk chunk = new KnowledgeChunk();
        chunk.setDocumentId(dto.getDocumentId());
        chunk.setChunkIndex(dto.getChunkIndex());
        chunk.setContent(dto.getContent());
        chunk.setTokenCount(dto.getTokenCount());
        chunk.setEmbedding(dto.getEmbedding());
        return success("分块创建成功",
                KnowledgeChunkVO.from(knowledgeChunkService.create(chunk)));
    }

    @GetMapping("/knowledge-chunks/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        return success("查询成功",
                KnowledgeChunkVO.from(knowledgeChunkService.getById(id)));
    }

    @PutMapping("/knowledge-chunks/{id}")
    public Map<String, Object> update(@PathVariable Long id,
                                      @Valid @RequestBody KnowledgeChunkUpdateDTO dto) {
        KnowledgeChunk chunk = new KnowledgeChunk();
        chunk.setId(id);
        chunk.setChunkIndex(dto.getChunkIndex());
        chunk.setContent(dto.getContent());
        chunk.setTokenCount(dto.getTokenCount());
        chunk.setEmbedding(dto.getEmbedding());
        return success("分块更新成功",
                KnowledgeChunkVO.from(knowledgeChunkService.update(chunk)));
    }

    @DeleteMapping("/knowledge-chunks/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        knowledgeChunkService.delete(id);
        return success("分块删除成功", null);
    }

    @GetMapping("/knowledge-chunks")
    public Map<String, Object> list(@RequestParam Long documentId) {
        List<KnowledgeChunkVO> chunks = knowledgeChunkService.getByDocumentId(documentId).stream()
                .map(KnowledgeChunkVO::from)
                .toList();
        return success("查询成功", chunks);
    }

    @GetMapping("/knowledge-documents/{documentId}/chunks")
    public Map<String, Object> getByDocumentId(@PathVariable Long documentId) {
        List<KnowledgeChunkVO> chunks = knowledgeChunkService.getByDocumentId(documentId).stream()
                .map(KnowledgeChunkVO::from)
                .toList();
        return success("查询成功", chunks);
    }

    private Map<String, Object> success(String message, Object data) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("code", 200);
        result.put("message", message);
        result.put("data", data);
        return result;
    }
}
