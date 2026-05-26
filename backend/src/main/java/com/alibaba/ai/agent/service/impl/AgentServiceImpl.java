package com.alibaba.ai.agent.service.impl;

import com.alibaba.ai.agent.dto.AgentDTO;
import com.alibaba.ai.agent.entity.Agent;
import com.alibaba.ai.agent.repository.AgentRepository;
import com.alibaba.ai.agent.service.AgentService;
import com.alibaba.ai.common.dto.PageResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AgentServiceImpl implements AgentService {

    private final AgentRepository agentRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public Agent create(AgentDTO agentDTO) {
        Agent agent = new Agent();
        agent.setName(agentDTO.getName());
        agent.setDescription(agentDTO.getDescription());
        agent.setSystemPrompt(agentDTO.getSystemPrompt());
        agent.setLocalModelId(agentDTO.getLocalModelId());
        agent.setSkillIds(convertListToString(agentDTO.getSkillIds()));
        agent.setToolIds(convertListToString(agentDTO.getToolIds()));
        agent.setRagIds(convertListToString(agentDTO.getRagIds()));
        agent.setGrayConfig(agentDTO.getGrayConfig());
        return agentRepository.save(agent);
    }

    @Override
    @Transactional
    public Agent update(Long id, AgentDTO agentDTO) {
        Agent agent = agentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agent not found"));
        agent.setName(agentDTO.getName());
        agent.setDescription(agentDTO.getDescription());
        agent.setSystemPrompt(agentDTO.getSystemPrompt());
        agent.setLocalModelId(agentDTO.getLocalModelId());
        agent.setSkillIds(convertListToString(agentDTO.getSkillIds()));
        agent.setToolIds(convertListToString(agentDTO.getToolIds()));
        agent.setRagIds(convertListToString(agentDTO.getRagIds()));
        agent.setGrayConfig(agentDTO.getGrayConfig());
        return agentRepository.save(agent);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Agent agent = agentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agent not found"));
        agent.setIsDeleted(true);
        agentRepository.save(agent);
    }

    @Override
    public Agent getById(Long id) {
        return agentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agent not found"));
    }

    @Override
    public List<Agent> list(AgentDTO query) {
        Agent.AgentStatus status = null;
        if (query.getStatus() != null) {
            status = Agent.AgentStatus.valueOf(query.getStatus());
        }
        return agentRepository.findByConditions(query.getName(), status);
    }

    @Override
    public PageResult<Agent> page(AgentDTO query, int page, int size) {
        List<Agent> all = list(query);
        int start = (page - 1) * size;
        int end = Math.min(start + size, all.size());
        List<Agent> pageData = start < all.size() ? all.subList(start, end) : Collections.emptyList();
        return PageResult.of(all.size(), page, size, pageData);
    }

    @Override
    @Transactional
    public void changeStatus(Long id, Agent.AgentStatus status) {
        Agent agent = getById(id);
        agent.setStatus(status);
        agentRepository.save(agent);
    }

    @Override
    @Transactional
    public Agent clone(Long id, String newName) {
        Agent source = getById(id);
        Agent clone = new Agent();
        clone.setName(newName);
        clone.setDescription(source.getDescription());
        clone.setSystemPrompt(source.getSystemPrompt());
        clone.setLocalModelId(source.getLocalModelId());
        clone.setSkillIds(source.getSkillIds());
        clone.setToolIds(source.getToolIds());
        clone.setRagIds(source.getRagIds());
        clone.setGrayConfig(source.getGrayConfig());
        clone.setStatus(Agent.AgentStatus.DRAFT);
        return agentRepository.save(clone);
    }

    @Override
    public Map<String, Object> getVersionInfo(Long id) {
        Agent agent = getById(id);
        Map<String, Object> info = new HashMap<>();
        info.put("versionCount", agent.getVersionCount());
        info.put("currentVersion", agent.getCurrentVersion());
        return info;
    }

    @Override
    @Transactional
    public void rollback(Long id, Integer version) {
        Agent agent = getById(id);
        agent.setCurrentVersion(version);
        agentRepository.save(agent);
    }

    @Override
    @Transactional
    public Map<String, Object> publish(Long id, String grayConfig) {
        Agent agent = getById(id);
        agent.setStatus(Agent.AgentStatus.PUBLISHED);
        agent.setGrayConfig(grayConfig);
        agent.setVersionCount(agent.getVersionCount() + 1);
        agent.setCurrentVersion(agent.getVersionCount());
        agentRepository.save(agent);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("version", agent.getCurrentVersion());
        return result;
    }

    @Override
    @Transactional
    public void offline(Long id) {
        Agent agent = getById(id);
        agent.setStatus(Agent.AgentStatus.OFFLINE);
        agentRepository.save(agent);
    }

    private String convertListToString(List<Long> list) {
        if (list == null || list.isEmpty()) {
            return "[]";
        }
        try {
            return objectMapper.writeValueAsString(list);
        } catch (JsonProcessingException e) {
            return "[]";
        }
    }
}
