package com.alibaba.ai.agent.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "tb_agent")
@EntityListeners(AuditingEntityListener.class)
public class Agent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    @Column(name = "system_prompt", length = 4000)
    private String systemPrompt;

    @Column(name = "local_model_id")
    private Long localModelId;

    @Enumerated(EnumType.STRING)
    private AgentStatus status = AgentStatus.DRAFT;

    @Column(name = "skill_ids", length = 1000)
    private String skillIds;

    @Column(name = "tool_ids", length = 1000)
    private String toolIds;

    @Column(name = "rag_ids", length = 1000)
    private String ragIds;

    @Column(name = "version_count")
    private Integer versionCount = 1;

    @Column(name = "current_version")
    private Integer currentVersion = 1;

    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "updated_by")
    private Long updatedBy;

    @Column(name = "gray_config", columnDefinition = "JSON")
    private String grayConfig;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum AgentStatus {
        DRAFT,      // 草稿
        TESTING,    // 测试
        PUBLISHED,  // 已发布
        OFFLINE     // 已下线
    }
}
