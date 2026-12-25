package com.enterprise.rag.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class KnowledgeBase {

    private Long id;

    private String name;

    private String description;

    private Long createdBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
