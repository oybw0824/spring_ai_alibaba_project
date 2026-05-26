package com.alibaba.ai.tool.service;

import com.alibaba.ai.common.dto.PageResult;
import com.alibaba.ai.tool.dto.ToolDTO;
import com.alibaba.ai.tool.entity.Tool;

import java.util.List;
import java.util.Map;

public interface ToolService {

    Tool create(ToolDTO toolDTO);

    Tool update(Long id, ToolDTO toolDTO);

    void delete(Long id);

    Tool getById(Long id);

    List<Tool> list(ToolDTO query);

    PageResult<Tool> page(ToolDTO query, int page, int size);

    void bind(Long id, Map<String, Object> bindInfo);

    void unbind(Long id);

    Map<String, Object> execute(Long id, Map<String, Object> params);

    Map<String, Object> test(Long id, Map<String, Object> testParams);

    Map<String, Object> getSchema(Long id);

    void enable(Long id);

    void disable(Long id);
}
