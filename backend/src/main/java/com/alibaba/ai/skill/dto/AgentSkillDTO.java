package com.alibaba.ai.skill.dto;

import lombok.Data;

import java.util.List;

/**
 * Agent Skill DTO
 *
 * 对应 Spring AI Alibaba 1.1.2.0 Agent Skills SKILL.md 格式：
 *
 * ---
 * name: skill-name
 * description: This skill should be used when...
 * ---
 * # 技能名称
 *
 * 正文：功能说明、使用方法、可用资源列表等
 */
@Data
public class AgentSkillDTO {

    private Long id;
    private String name;
    private String description;
    private String skillType;
    private String skillPath;
    private String skillContent;
    private String metadata;
    private String toolBindings;
    private Boolean isEnabled;
    private Boolean isHotReload;
    private List<SkillFile> files;
    private Integer page = 1;
    private Integer size = 10;

    @Data
    public static class SkillFile {
        private String path;
        private String content;
        private String type;
    }
}
