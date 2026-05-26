package com.alibaba.ai.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "tb_local_model")
@EntityListeners(AuditingEntityListener.class)
public class LocalModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "model_type")
    @Enumerated(EnumType.STRING)
    private ModelType modelType;

    @Column(name = "model_path", length = 500)
    private String modelPath;

    @Column(name = "model_name", length = 100)
    private String modelName;

    @Column(name = "api_endpoint", length = 500)
    private String apiEndpoint;

    @Column(name = "port")
    private Integer port;

    @Enumerated(EnumType.STRING)
    private ModelStatus status = ModelStatus.STOPPED;

    @Column(name = "is_enabled")
    private Boolean isEnabled = true;

    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum ModelType {
        OLLAMA,     // Ollama模型
        TRANSFORMERS, // HuggingFace Transformers
        TENSORRT,   // TensorRT优化
        TRITON,     // Triton推理服务器
        CUSTOM      // 自定义
    }

    public enum ModelStatus {
        STARTING,   // 启动中
        RUNNING,    // 运行中
        STOPPING,   // 停止中
        STOPPED     // 已停止
    }
}
