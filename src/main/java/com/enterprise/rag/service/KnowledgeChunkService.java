package com.enterprise.rag.service;

import com.enterprise.rag.entity.KnowledgeChunk;
import com.enterprise.rag.mapper.KnowledgeChunkMapper;
import com.enterprise.rag.mapper.KnowledgeDocumentMapper;
import com.enterprise.rag.service.embedding.EmbeddingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class KnowledgeChunkService {

    private final KnowledgeChunkMapper knowledgeChunkMapper;
    private final KnowledgeDocumentMapper knowledgeDocumentMapper;

    @Transactional
    public KnowledgeChunk create(KnowledgeChunk chunk) {
        if (chunk == null) {
            throw new IllegalArgumentException("切片信息不能为空");
        }
        validateRequiredFields(chunk);
        requireDocument(chunk.getDocumentId());
        List<KnowledgeChunk> sameIndex = knowledgeChunkMapper.selectByDocumentIdAndIndex(
                chunk.getDocumentId(), chunk.getChunkIndex());
        if (sameIndex != null && !sameIndex.isEmpty()) {
            throw new IllegalStateException("文档切片序号已存在: documentId=" + chunk.getDocumentId()
                    + ", chunkIndex=" + chunk.getChunkIndex());
        }
        if (chunk.getCreatedAt() == null) {
            chunk.setCreatedAt(LocalDateTime.now());
        }
        chunk.setId(null);
        knowledgeChunkMapper.insert(chunk);
        return chunk;
    }

    public KnowledgeChunk getById(Long id) {
        return requireChunk(id);
    }

    public List<KnowledgeChunk> getByDocumentId(Long documentId) {
        requireDocument(documentId);
        return knowledgeChunkMapper.selectByDocumentId(documentId);
    }

    @Transactional
    public KnowledgeChunk update(KnowledgeChunk chunk) {
        if (chunk == null) {
            throw new IllegalArgumentException("切片信息不能为空");
        }
        requireId(chunk.getId(), "切片ID");
        KnowledgeChunk existing = requireChunk(chunk.getId());
        if (chunk.getDocumentId() == null) {
            chunk.setDocumentId(existing.getDocumentId());
        }
        if (chunk.getChunkIndex() == null) {
            chunk.setChunkIndex(existing.getChunkIndex());
        }
        if (chunk.getContent() == null) {
            chunk.setContent(existing.getContent());
        }
        validateRequiredFields(chunk);
        List<KnowledgeChunk> sameIndex = knowledgeChunkMapper.selectByDocumentIdAndIndex(
                chunk.getDocumentId(), chunk.getChunkIndex());
        boolean indexOccupied = sameIndex != null && sameIndex.stream()
                .anyMatch(item -> !item.getId().equals(chunk.getId()));
        if (indexOccupied) {
            throw new IllegalStateException("文档切片序号已存在: documentId=" + chunk.getDocumentId()
                    + ", chunkIndex=" + chunk.getChunkIndex());
        }
        int rows = knowledgeChunkMapper.updateById(chunk);
        if (rows == 0) {
            throw new IllegalStateException("切片修改失败，切片不存在: id=" + chunk.getId());
        }
        return chunk;
    }

    @Transactional
    public void delete(Long id) {
        requireChunk(id);
        int rows = knowledgeChunkMapper.deleteById(id);
        if (rows == 0) {
            throw new IllegalStateException("切片删除失败，切片不存在: id=" + id);
        }
    }

    @Transactional
    public void deleteByDocumentId(Long documentId) {
        requireDocument(documentId);
        knowledgeChunkMapper.deleteByDocumentId(documentId);
    }

    private KnowledgeChunk requireChunk(Long id) {
        requireId(id, "切片ID");
        KnowledgeChunk chunk = knowledgeChunkMapper.selectById(id);
        if (chunk == null) {
            throw new IllegalStateException("切片不存在: id=" + id);
        }
        return chunk;
    }

    private void requireDocument(Long documentId) {
        requireId(documentId, "文档ID");
        if (knowledgeDocumentMapper.selectById(documentId) == null) {
            throw new IllegalStateException("文档不存在: id=" + documentId);
        }
    }

    private void validateRequiredFields(KnowledgeChunk chunk) {
        requireId(chunk.getDocumentId(), "文档ID");
        if (chunk.getChunkIndex() == null) {
            throw new IllegalArgumentException("切片序号不能为空");
        }
        if (chunk.getChunkIndex() < 0) {
            throw new IllegalArgumentException("切片序号不能为负数");
        }
        if (chunk.getContent() == null) {
            throw new IllegalArgumentException("切片内容不能为空");
        }
    }

    private void requireId(Long id, String name) {
        if (id == null) {
            throw new IllegalArgumentException(name + "不能为空");
        }
    }
}
