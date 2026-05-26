package com.alibaba.ai.deploy.controller;

import com.alibaba.ai.common.dto.PageResult;
import com.alibaba.ai.deploy.dto.ApiDeployDTO;
import com.alibaba.ai.deploy.entity.ApiDeploy;
import com.alibaba.ai.deploy.service.DeployApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/deploy")
@RequiredArgsConstructor
public class DeployApiController {

    private final DeployApiService deployApiService;

    @PostMapping("/api")
    public ApiDeploy create(@RequestBody ApiDeployDTO deployDTO) {
        return deployApiService.create(deployDTO);
    }

    @PutMapping("/api/{id}")
    public ApiDeploy update(@PathVariable Long id, @RequestBody ApiDeployDTO deployDTO) {
        return deployApiService.update(id, deployDTO);
    }

    @DeleteMapping("/api/{id}")
    public void delete(@PathVariable Long id) {
        deployApiService.delete(id);
    }

    @GetMapping("/api/{id}")
    public ApiDeploy getById(@PathVariable Long id) {
        return deployApiService.getById(id);
    }

    @GetMapping("/api")
    public List<ApiDeploy> list(ApiDeployDTO query) {
        return deployApiService.list(query);
    }

    @PostMapping("/api/page")
    public PageResult<ApiDeploy> page(@RequestBody ApiDeployDTO query, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        return deployApiService.page(query, page, size);
    }

    @PostMapping("/api/{id}/publish")
    public Map<String, Object> publish(@PathVariable Long id) {
        return deployApiService.publish(id);
    }

    @PostMapping("/api/{id}/rollback")
    public void rollback(@PathVariable Long id) {
        deployApiService.rollback(id);
    }

    @PostMapping("/api/{id}/start")
    public void start(@PathVariable Long id) {
        deployApiService.start(id);
    }

    @PostMapping("/api/{id}/stop")
    public void stop(@PathVariable Long id) {
        deployApiService.stop(id);
    }

    @GetMapping("/api/{id}/metrics")
    public Map<String, Object> getMetrics(@PathVariable Long id) {
        return deployApiService.getMetrics(id);
    }

    @GetMapping("/api/{id}/access-logs")
    public List<Map<String, Object>> getAccessLogs(@PathVariable Long id) {
        return deployApiService.getAccessLogs(id);
    }
}
