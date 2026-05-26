package com.alibaba.ai.rag.dto;

import lombok.Data;

@Data
public class RagKnowledgeDTO {
    private Long id;
    private String title;
    private String content;
    private String knowledgeType;
    private String sourceType;
    private String sourceUrl;
    private String category;
    private String tags;
    private Integer page = 1;
    private Integer size = 10;
}
