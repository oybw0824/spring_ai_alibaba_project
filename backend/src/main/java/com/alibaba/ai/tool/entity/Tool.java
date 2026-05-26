package com.alibaba.ai.tool.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "tb_tool")
@EntityListeners(AuditingEntityListener.class)
public class Tool {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(name = "tool_type")
    @Enumerated(EnumType.STRING)
    private ToolType toolType;

    @Column(name = "tool_provider")
    private String toolProvider;

    @Column(name = "connection_config", columnDefinition = "TEXT")
    private String connectionConfig;

    @Column(name = "tool_schema", columnDefinition = "TEXT")
    private String toolSchema;

    @Column(name = "security_level")
    @Enumerated(EnumType.STRING)
    private SecurityLevel securityLevel = SecurityLevel.LOW;

    @Column(name = "timeout_seconds")
    private Integer timeoutSeconds = 30;

    @Column(name = "is_enabled")
    private Boolean isEnabled = true;

    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    @Column(name = "created_by")
    private Long createdBy;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum ToolType {
        API,         // REST API
        DATABASE,    // 数据库工具
        SHELL,       // Shell命令
        PYTHON,      // Python脚本
        WEBHOOK,     // Webhook
        LOCAL        // 本地工具
    }

    public enum SecurityLevel {
        LOW,
        MEDIUM,
        HIGH,
        CRITICAL
    }
}
