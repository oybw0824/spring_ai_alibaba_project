package com.alibaba.ai.chat.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ChatRequestDTO {
    private String message;
    private String role = "user";
    private Long agentId;
    private Long dialogId;
    private Map<String, Object> context;
    private Integer maxTokens;
    private Double temperature;
    private List<Map<String, Object>> history;
}
