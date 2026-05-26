package com.alibaba.ai.deploy.service;

import com.alibaba.ai.common.dto.PageResult;
import com.alibaba.ai.deploy.dto.ApiDeployDTO;
import com.alibaba.ai.deploy.entity.ApiDeploy;

import java.util.List;
import java.util.Map;

public interface DeployApiService {

    ApiDeploy create(ApiDeployDTO deployDTO);

    ApiDeploy update(Long id, ApiDeployDTO deployDTO);

    void delete(Long id);

    ApiDeploy getById(Long id);

    List<ApiDeploy> list(ApiDeployDTO query);

    PageResult<ApiDeploy> page(ApiDeployDTO query, int page, int size);

    Map<String, Object> publish(Long id);

    void rollback(Long id);

    void start(Long id);

    void stop(Long id);

    Map<String, Object> getMetrics(Long id);

    List<Map<String, Object>> getAccessLogs(Long id);
}
