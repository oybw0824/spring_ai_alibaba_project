package com.alibaba.ai.deploy.service.impl;

import com.alibaba.ai.common.dto.PageResult;
import com.alibaba.ai.deploy.dto.ApiDeployDTO;
import com.alibaba.ai.deploy.entity.ApiDeploy;
import com.alibaba.ai.deploy.repository.ApiDeployRepository;
import com.alibaba.ai.deploy.service.DeployApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DeployApiServiceImpl implements DeployApiService {

    private final ApiDeployRepository apiDeployRepository;

    @Override
    @Transactional
    public ApiDeploy create(ApiDeployDTO deployDTO) {
        ApiDeploy deploy = new ApiDeploy();
        deploy.setName(deployDTO.getName());
        deploy.setDescription(deployDTO.getDescription());
        deploy.setAgentId(deployDTO.getAgentId());
        deploy.setApiPath(deployDTO.getApiPath());
        deploy.setEndpoint(deployDTO.getEndpoint());
        return apiDeployRepository.save(deploy);
    }

    @Override
    @Transactional
    public ApiDeploy update(Long id, ApiDeployDTO deployDTO) {
        ApiDeploy deploy = apiDeployRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Deploy not found"));
        deploy.setName(deployDTO.getName());
        deploy.setDescription(deployDTO.getDescription());
        deploy.setApiPath(deployDTO.getApiPath());
        return apiDeployRepository.save(deploy);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ApiDeploy deploy = apiDeployRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Deploy not found"));
        deploy.setIsDeleted(true);
        apiDeployRepository.save(deploy);
    }

    @Override
    public ApiDeploy getById(Long id) {
        return apiDeployRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Deploy not found"));
    }

    @Override
    public List<ApiDeploy> list(ApiDeployDTO query) {
        return apiDeployRepository.findByIsDeletedFalse();
    }

    @Override
    public PageResult<ApiDeploy> page(ApiDeployDTO query, int page, int size) {
        List<ApiDeploy> all = list(query);
        int start = (page - 1) * size;
        int end = Math.min(start + size, all.size());
        List<ApiDeploy> pageData = start < all.size() ? all.subList(start, end) : Collections.emptyList();
        return PageResult.of(all.size(), page, size, pageData);
    }

    @Override
    @Transactional
    public Map<String, Object> publish(Long id) {
        ApiDeploy deploy = getById(id);
        deploy.setStatus(ApiDeploy.DeployStatus.PUBLISHED);
        deploy.setVersion(deploy.getVersion() + 1);
        apiDeployRepository.save(deploy);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("version", deploy.getVersion());
        return result;
    }

    @Override
    @Transactional
    public void rollback(Long id) {
        ApiDeploy deploy = getById(id);
        // 回滚逻辑
    }

    @Override
    @Transactional
    public void start(Long id) {
        ApiDeploy deploy = getById(id);
        deploy.setStatus(ApiDeploy.DeployStatus.RUNNING);
        apiDeployRepository.save(deploy);
    }

    @Override
    @Transactional
    public void stop(Long id) {
        ApiDeploy deploy = getById(id);
        deploy.setStatus(ApiDeploy.DeployStatus.STOPPED);
        apiDeployRepository.save(deploy);
    }

    @Override
    public Map<String, Object> getMetrics(Long id) {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("requests", 0);
        metrics.put("avgLatency", 0);
        metrics.put("errors", 0);
        return metrics;
    }

    @Override
    public List<Map<String, Object>> getAccessLogs(Long id) {
        return Collections.emptyList();
    }
}
