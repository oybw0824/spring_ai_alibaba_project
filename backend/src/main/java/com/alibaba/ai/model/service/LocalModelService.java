package com.alibaba.ai.model.service;

import com.alibaba.ai.common.dto.PageResult;
import com.alibaba.ai.model.dto.LocalModelDTO;
import com.alibaba.ai.model.entity.LocalModel;

import java.util.List;
import java.util.Map;

public interface LocalModelService {

    LocalModel create(LocalModelDTO modelDTO);

    LocalModel update(Long id, LocalModelDTO modelDTO);

    void delete(Long id);

    LocalModel getById(Long id);

    List<LocalModel> list(LocalModelDTO query);

    PageResult<LocalModel> page(LocalModelDTO query, int page, int size);

    void start(Long id);

    void stop(Long id);

    Map<String, Object> getStatus(Long id);

    Map<String, Object> test(Long id, Map<String, Object> testData);

    Map<String, Object> getMetrics(Long id);

    void enable(Long id);

    void disable(Long id);
}
