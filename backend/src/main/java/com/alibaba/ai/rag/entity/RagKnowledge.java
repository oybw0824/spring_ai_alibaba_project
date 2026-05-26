package com.alibaba.ai.rag.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "tb_rag_knowledge")
@EntityListeners(AuditingEntityListener.class)
public class RagKnowledge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "knowledge_type")
    @Enumerated(EnumType.STRING)
    private KnowledgeType knowledgeType;

    @Column(name = "source_type")
    @Enumerated(EnumType.STRING)
    private SourceType sourceType;

    @Column(name = "source_url", length = 500)
    private String sourceUrl;

    @Column(name = "category")
    private String category;

    @Column(name = "tags", length = 500)
    private String tags;

    @Column(name = "is_indexed")
    private Boolean isIndexed = false;

    @Column(name = "vector_id", length = 100)
    private String vectorId;

    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum KnowledgeType {
        DOCUMENT,   // 文档
        FAQ,        // 常见问题
        MANUAL,     // 手册
        POLICY,     // 政策
        NEWS,       // 新闻
        OTHER       // 其他
    }

    public enum SourceType {
        UPLOAD,     // 上传
        CRAWL,      // 爬虫
        API,        // API导入
        MANUAL      // 手动录入
    }
}
