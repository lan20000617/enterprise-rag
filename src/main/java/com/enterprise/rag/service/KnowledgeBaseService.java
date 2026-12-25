package com.enterprise.rag.service;

import com.enterprise.rag.entity.KnowledgeBase;
import com.enterprise.rag.entity.KnowledgeDocument;
import com.enterprise.rag.mapper.KnowledgeBaseMapper;
import com.enterprise.rag.mapper.KnowledgeDocumentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class KnowledgeBaseService {

    private final KnowledgeBaseMapper knowledgeBaseMapper;
    private final KnowledgeDocumentMapper knowledgeDocumentMapper;

    @Transactional
    public KnowledgeBase create(KnowledgeBase knowledgeBase) {
        if (knowledgeBase == null) {
            throw new IllegalArgumentException("知识库信息不能为空");
        }
        validateName(knowledgeBase.getName());
        LocalDateTime now = LocalDateTime.now();
        if (knowledgeBase.getCreatedAt() == null) {
            knowledgeBase.setCreatedAt(now);
        }
        if (knowledgeBase.getUpdatedAt() == null) {
            knowledgeBase.setUpdatedAt(now);
        }
        knowledgeBase.setId(null);
        knowledgeBaseMapper.insert(knowledgeBase);
        return knowledgeBase;
    }

    public KnowledgeBase getById(Long id) {
        return requireKnowledgeBase(id);
    }

    @Transactional
    public KnowledgeBase update(KnowledgeBase knowledgeBase) {
        if (knowledgeBase == null) {
            throw new IllegalArgumentException("知识库信息不能为空");
        }
        requireId(knowledgeBase.getId());
        KnowledgeBase existing = requireKnowledgeBase(knowledgeBase.getId());
        if (knowledgeBase.getName() == null) {
            knowledgeBase.setName(existing.getName());
        }
        validateName(knowledgeBase.getName());
        if (knowledgeBase.getUpdatedAt() == null) {
            knowledgeBase.setUpdatedAt(LocalDateTime.now());
        }
        int rows = knowledgeBaseMapper.updateById(knowledgeBase);
        if (rows == 0) {
            throw new IllegalStateException("知识库修改失败，知识库不存在: id=" + knowledgeBase.getId());
        }
        return knowledgeBase;
    }

    @Transactional
    public void delete(Long id) {
        requireKnowledgeBase(id);
        List<KnowledgeDocument> documents = knowledgeDocumentMapper.selectByKnowledgeBaseId(id);
        if (documents != null && !documents.isEmpty()) {
            throw new IllegalStateException("知识库仍存在关联文档，不能直接删除: id=" + id);
        }
        int rows = knowledgeBaseMapper.deleteById(id);
        if (rows == 0) {
            throw new IllegalStateException("知识库删除失败，知识库不存在: id=" + id);
        }
    }

    public List<KnowledgeBase> list() {
        return knowledgeBaseMapper.selectAll();
    }

    private KnowledgeBase requireKnowledgeBase(Long id) {
        requireId(id);
        KnowledgeBase knowledgeBase = knowledgeBaseMapper.selectById(id);
        if (knowledgeBase == null) {
            throw new IllegalStateException("知识库不存在: id=" + id);
        }
        return knowledgeBase;
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("知识库名称不能为空");
        }
    }

    private void requireId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("知识库ID不能为空");
        }
    }
}
