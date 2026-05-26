package com.alibaba.ai.deploy.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "tb_api_deploy")
@EntityListeners(AuditingEntityListener.class)
public class ApiDeploy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(name = "agent_id")
    private Long agentId;

    @Column(name = "api_path", length = 500)
    private String apiPath;

    @Enumerated(EnumType.STRING)
    private DeployStatus status = DeployStatus.DRAFT;

    @Column(name = "endpoint", length = 500)
    private String endpoint;

    @Column(name = "version")
    private Integer version = 1;

    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum DeployStatus {
        DRAFT,      // 草稿
        PUBLISHED,  // 已发布
        RUNNING,    // 运行中
        STOPPED,    // 已停止
        ERROR       // 错误
    }
}
