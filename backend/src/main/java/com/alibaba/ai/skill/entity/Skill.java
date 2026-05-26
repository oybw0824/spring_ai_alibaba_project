package com.alibaba.ai.skill.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "tb_skill")
@EntityListeners(AuditingEntityListener.class)
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(length = 500)
    private String category;

    @Column(length = 500)
    private String tags;

    @Column(name = "skill_type")
    @Enumerated(EnumType.STRING)
    private SkillType skillType = SkillType.CUSTOM;

    @Column(name = "execution_mode")
    @Enumerated(EnumType.STRING)
    private ExecutionMode executionMode = ExecutionMode.SEQUENCE;

    @Column(name = "skill_config", columnDefinition = "TEXT")
    private String skillConfig;

    @Column(name = "business_rules", columnDefinition = "TEXT")
    private String businessRules;

    @Column(name = "version")
    private Integer version = 1;

    @Column(name = "is_hot_load")
    private Boolean isHotLoad = false;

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

    public enum SkillType {
        SYSTEM,     // 系统内置
        CUSTOM,     // 自定义
        TEMPLATE    // 模板
    }

    public enum ExecutionMode {
        SEQUENCE,   // 顺序执行
        BRANCH,     // 分支执行
        LOOP,       // 循环执行
        SUB_SKILL   // 子Skill调用
    }
}
