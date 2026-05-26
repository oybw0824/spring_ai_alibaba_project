package com.alibaba.ai.model.dto;

import lombok.Data;

@Data
public class LocalModelDTO {
    private Long id;
    private String name;
    private String description;
    private String modelType;
    private String modelPath;
    private String modelName;
    private String apiEndpoint;
    private Integer port;
    private String status;
    private Boolean isEnabled;
    private Integer page = 1;
    private Integer size = 10;
}
