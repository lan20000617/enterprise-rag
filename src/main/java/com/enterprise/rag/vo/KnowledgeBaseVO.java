package com.enterprise.rag.vo;

import com.enterprise.rag.entity.KnowledgeBase;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class KnowledgeBaseVO {

    private Long id;

    private String name;

    private String description;

    private Long createdBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public static KnowledgeBaseVO from(KnowledgeBase knowledgeBase) {
        if (knowledgeBase == null) {
            return null;
        }
        KnowledgeBaseVO vo = new KnowledgeBaseVO();
        vo.setId(knowledgeBase.getId());
        vo.setName(knowledgeBase.getName());
        vo.setDescription(knowledgeBase.getDescription());
        vo.setCreatedBy(knowledgeBase.getCreatedBy());
        vo.setCreatedAt(knowledgeBase.getCreatedAt());
        vo.setUpdatedAt(knowledgeBase.getUpdatedAt());
        return vo;
    }
}
