package com.alibaba.ai.deploy.dto;

import lombok.Data;

@Data
public class ApiDeployDTO {
    private Long id;
    private String name;
    private String description;
    private Long agentId;
    private String apiPath;
    private String status;
    private String endpoint;
    private Integer page = 1;
    private Integer size = 10;
}
