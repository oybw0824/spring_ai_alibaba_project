package com.alibaba.ai.tool.dto;

import lombok.Data;

import java.util.Map;

@Data
public class ToolDTO {
    private Long id;
    private String name;
    private String description;
    private String toolType;
    private String toolProvider;
    private Map<String, Object> connectionConfig;
    private Map<String, Object> toolSchema;
    private String securityLevel;
    private Integer timeoutSeconds;
    private Boolean isEnabled;
    private Integer page = 1;
    private Integer size = 10;
}
