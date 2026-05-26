package com.alibaba.ai.skill.dto;

import lombok.Data;

import java.util.Map;

@Data
public class SkillDTO {
    private Long id;
    private String name;
    private String description;
    private String category;
    private String tags;
    private String skillType;
    private String executionMode;
    private Map<String, Object> skillConfig;
    private Map<String, Object> businessRules;
    private Integer page = 1;
    private Integer size = 10;
}
