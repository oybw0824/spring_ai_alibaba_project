package com.alibaba.ai.agent.controller;

import com.alibaba.ai.agent.dto.AgentDTO;
import com.alibaba.ai.agent.entity.Agent;
import com.alibaba.ai.agent.service.AgentService;
import com.alibaba.ai.common.dto.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/agents")
@RequiredArgsConstructor
public class AgentController {

    private final AgentService agentService;

    @PostMapping
    public Agent create(@RequestBody AgentDTO agentDTO) {
        return agentService.create(agentDTO);
    }

    @PutMapping("/{id}")
    public Agent update(@PathVariable Long id, @RequestBody AgentDTO agentDTO) {
        return agentService.update(id, agentDTO);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        agentService.delete(id);
    }

    @GetMapping("/{id}")
    public Agent getById(@PathVariable Long id) {
        return agentService.getById(id);
    }

    @GetMapping
    public List<Agent> list(AgentDTO query) {
        return agentService.list(query);
    }

    @PostMapping("/page")
    public PageResult<Agent> page(@RequestBody AgentDTO query, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        return agentService.page(query, page, size);
    }

    @PutMapping("/{id}/status")
    public void changeStatus(@PathVariable Long id, @RequestParam Agent.AgentStatus status) {
        agentService.changeStatus(id, status);
    }

    @PostMapping("/{id}/clone")
    public Agent clone(@PathVariable Long id, @RequestParam String newName) {
        return agentService.clone(id, newName);
    }

    @GetMapping("/{id}/versions")
    public Map<String, Object> getVersionInfo(@PathVariable Long id) {
        return agentService.getVersionInfo(id);
    }

    @PostMapping("/{id}/rollback")
    public void rollback(@PathVariable Long id, @RequestParam Integer version) {
        agentService.rollback(id, version);
    }

    @PostMapping("/{id}/publish")
    public Map<String, Object> publish(@PathVariable Long id, @RequestBody(required = false) String grayConfig) {
        return agentService.publish(id, grayConfig);
    }

    @PostMapping("/{id}/offline")
    public void offline(@PathVariable Long id) {
        agentService.offline(id);
    }
}
