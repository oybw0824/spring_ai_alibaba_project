package com.alibaba.ai.agent.dto;

import lombok.Data;

import java.util.List;

@Data
public class AgentDTO {
    private Long id;
    private String name;
    private String description;
    private String systemPrompt;
    private Long localModelId;
    private String status;
    private List<Long> skillIds;
    private List<Long> toolIds;
    private List<Long> ragIds;
    private String grayConfig;
    private Integer page = 1;
    private Integer size = 10;
}
