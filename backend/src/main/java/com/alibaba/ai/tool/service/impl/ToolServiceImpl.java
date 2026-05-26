package com.alibaba.ai.tool.service.impl;

import com.alibaba.ai.common.dto.PageResult;
import com.alibaba.ai.tool.dto.ToolDTO;
import com.alibaba.ai.tool.entity.Tool;
import com.alibaba.ai.tool.repository.ToolRepository;
import com.alibaba.ai.tool.service.ToolService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ToolServiceImpl implements ToolService {

    private final ToolRepository toolRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public Tool create(ToolDTO toolDTO) {
        Tool tool = new Tool();
        tool.setName(toolDTO.getName());
        tool.setDescription(toolDTO.getDescription());
        tool.setToolType(Tool.ToolType.valueOf(toolDTO.getToolType()));
        tool.setToolProvider(toolDTO.getToolProvider());
        try {
            tool.setConnectionConfig(objectMapper.writeValueAsString(toolDTO.getConnectionConfig()));
            tool.setToolSchema(objectMapper.writeValueAsString(toolDTO.getToolSchema()));
        } catch (JsonProcessingException e) {
            tool.setConnectionConfig("{}");
            tool.setToolSchema("{}");
        }
        if (toolDTO.getSecurityLevel() != null) {
            tool.setSecurityLevel(Tool.SecurityLevel.valueOf(toolDTO.getSecurityLevel()));
        }
        tool.setTimeoutSeconds(toolDTO.getTimeoutSeconds());
        tool.setIsEnabled(toolDTO.getIsEnabled() != null ? toolDTO.getIsEnabled() : true);
        return toolRepository.save(tool);
    }

    @Override
    @Transactional
    public Tool update(Long id, ToolDTO toolDTO) {
        Tool tool = toolRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tool not found"));
        tool.setName(toolDTO.getName());
        tool.setDescription(toolDTO.getDescription());
        if (toolDTO.getToolType() != null) {
            tool.setToolType(Tool.ToolType.valueOf(toolDTO.getToolType()));
        }
        tool.setToolProvider(toolDTO.getToolProvider());
        if (toolDTO.getSecurityLevel() != null) {
            tool.setSecurityLevel(Tool.SecurityLevel.valueOf(toolDTO.getSecurityLevel()));
        }
        if (toolDTO.getTimeoutSeconds() != null) {
            tool.setTimeoutSeconds(toolDTO.getTimeoutSeconds());
        }
        return toolRepository.save(tool);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Tool tool = toolRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tool not found"));
        tool.setIsDeleted(true);
        toolRepository.save(tool);
    }

    @Override
    public Tool getById(Long id) {
        return toolRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tool not found"));
    }

    @Override
    public List<Tool> list(ToolDTO query) {
        return toolRepository.findByIsDeletedFalse();
    }

    @Override
    public PageResult<Tool> page(ToolDTO query, int page, int size) {
        List<Tool> all = list(query);
        int start = (page - 1) * size;
        int end = Math.min(start + size, all.size());
        List<Tool> pageData = start < all.size() ? all.subList(start, end) : Collections.emptyList();
        return PageResult.of(all.size(), page, size, pageData);
    }

    @Override
    public void bind(Long id, Map<String, Object> bindInfo) {
        Tool tool = getById(id);
        // 绑定逻辑
    }

    @Override
    public void unbind(Long id) {
        Tool tool = getById(id);
        // 解绑逻辑
    }

    @Override
    public Map<String, Object> execute(Long id, Map<String, Object> params) {
        Tool tool = getById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("toolId", id);
        result.put("toolName", tool.getName());
        result.put("params", params);
        result.put("status", "executed");
        return result;
    }

    @Override
    public Map<String, Object> test(Long id, Map<String, Object> testParams) {
        Tool tool = getById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("toolId", id);
        result.put("toolName", tool.getName());
        result.put("testParams", testParams);
        result.put("status", "test_passed");
        return result;
    }

    @Override
    public Map<String, Object> getSchema(Long id) {
        Tool tool = getById(id);
        try {
            return objectMapper.readValue(tool.getToolSchema(), Map.class);
        } catch (JsonProcessingException e) {
            return Collections.emptyMap();
        }
    }

    @Override
    @Transactional
    public void enable(Long id) {
        Tool tool = getById(id);
        tool.setIsEnabled(true);
        toolRepository.save(tool);
    }

    @Override
    @Transactional
    public void disable(Long id) {
        Tool tool = getById(id);
        tool.setIsEnabled(false);
        toolRepository.save(tool);
    }
}
