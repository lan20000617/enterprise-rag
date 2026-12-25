package com.enterprise.rag.vo;

import com.enterprise.rag.entity.KnowledgeDocument;
import lombok.Data;

@Data
public class KnowledgeDocumentStatusVO {

    private Long id;

    private String status;

    private String errorMessage;

    public static KnowledgeDocumentStatusVO from(KnowledgeDocument document) {
        if (document == null) {
            return null;
        }
        KnowledgeDocumentStatusVO vo = new KnowledgeDocumentStatusVO();
        vo.setId(document.getId());
        vo.setStatus(document.getStatus());
        vo.setErrorMessage(document.getErrorMessage());
        return vo;
    }
}
