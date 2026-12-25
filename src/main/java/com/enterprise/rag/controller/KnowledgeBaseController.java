package com.enterprise.rag.controller;

import com.enterprise.rag.dto.KnowledgeBaseCreateDTO;
import com.enterprise.rag.dto.KnowledgeBaseUpdateDTO;
import com.enterprise.rag.entity.KnowledgeBase;
import com.enterprise.rag.service.KnowledgeBaseService;
import com.enterprise.rag.vo.KnowledgeBaseVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/knowledge-bases")
@RequiredArgsConstructor
public class KnowledgeBaseController {

    private final KnowledgeBaseService knowledgeBaseService;

    @PostMapping
    public Map<String, Object> create(@Valid @RequestBody KnowledgeBaseCreateDTO dto) {
        KnowledgeBase knowledgeBase = new KnowledgeBase();
        knowledgeBase.setName(dto.getName());
        knowledgeBase.setDescription(dto.getDescription());
        knowledgeBase.setCreatedBy(dto.getCreatedBy());
        return success("知识库创建成功",
                KnowledgeBaseVO.from(knowledgeBaseService.create(knowledgeBase)));
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        return success("查询成功",
                KnowledgeBaseVO.from(knowledgeBaseService.getById(id)));
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable Long id,
                                      @Valid @RequestBody KnowledgeBaseUpdateDTO dto) {
        KnowledgeBase knowledgeBase = new KnowledgeBase();
        knowledgeBase.setId(id);
        knowledgeBase.setName(dto.getName());
        knowledgeBase.setDescription(dto.getDescription());
        knowledgeBase.setCreatedBy(dto.getCreatedBy());
        return success("知识库更新成功",
                KnowledgeBaseVO.from(knowledgeBaseService.update(knowledgeBase)));
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        knowledgeBaseService.delete(id);
        return success("知识库删除成功", null);
    }

    @GetMapping
    public Map<String, Object> list() {
        List<KnowledgeBaseVO> knowledgeBases = knowledgeBaseService.list().stream()
                .map(KnowledgeBaseVO::from)
                .toList();
        return success("查询成功", knowledgeBases);
    }

    private Map<String, Object> success(String message, Object data) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("code", 200);
        result.put("message", message);
        result.put("data", data);
        return result;
    }
}
