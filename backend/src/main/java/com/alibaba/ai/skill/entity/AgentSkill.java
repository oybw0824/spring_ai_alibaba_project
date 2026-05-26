package com.alibaba.ai.skill.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Agent Skill 实体
 *
 * 对应 Spring AI Alibaba 1.1.2.0 Agent Skills 技能目录结构：
 * skill-name/
 * ├── SKILL.md          # 必需：技能说明和元数据
 * ├── references/       # 可选：参考资料
 * ├── examples/         # 可选：示例
 * └── scripts/          # 可选：脚本
 */
@Data
@Entity
@Table(name = "tb_agent_skill")
@EntityListeners(AuditingEntityListener.class)
public class AgentSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "skill_type")
    @Enumerated(EnumType.STRING)
    private SkillType skillType = SkillType.CUSTOM;

    @Column(name = "skill_path", length = 255)
    private String skillPath;

    @Column(name = "skill_content", columnDefinition = "TEXT")
    private String skillContent;

    @Column(name = "metadata", columnDefinition = "JSON")
    private String metadata;

    @Column(name = "tool_bindings", columnDefinition = "JSON")
    private String toolBindings;

    @Column
    private Integer version = 1;

    @Column(name = "is_enabled")
    private Boolean isEnabled = true;

    @Column(name = "is_hot_reload")
    private Boolean isHotReload = true;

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
        SYSTEM,     // 系统内置技能
        CUSTOM,     // 自定义技能
        TEMPLATE    // 模板技能
    }
}
