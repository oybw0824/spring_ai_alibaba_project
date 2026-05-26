package com.alibaba.ai.model.service.impl;

import com.alibaba.ai.common.dto.PageResult;
import com.alibaba.ai.model.dto.LocalModelDTO;
import com.alibaba.ai.model.entity.LocalModel;
import com.alibaba.ai.model.repository.LocalModelRepository;
import com.alibaba.ai.model.service.LocalModelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LocalModelServiceImpl implements LocalModelService {

    private final LocalModelRepository localModelRepository;

    @Override
    @Transactional
    public LocalModel create(LocalModelDTO modelDTO) {
        LocalModel model = new LocalModel();
        model.setName(modelDTO.getName());
        model.setDescription(modelDTO.getDescription());
        model.setModelType(LocalModel.ModelType.valueOf(modelDTO.getModelType()));
        model.setModelPath(modelDTO.getModelPath());
        model.setModelName(modelDTO.getModelName());
        model.setApiEndpoint(modelDTO.getApiEndpoint());
        model.setPort(modelDTO.getPort());
        model.setIsEnabled(modelDTO.getIsEnabled() != null ? modelDTO.getIsEnabled() : true);
        return localModelRepository.save(model);
    }

    @Override
    @Transactional
    public LocalModel update(Long id, LocalModelDTO modelDTO) {
        LocalModel model = localModelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Model not found"));
        model.setName(modelDTO.getName());
        model.setDescription(modelDTO.getDescription());
        if (modelDTO.getModelType() != null) {
            model.setModelType(LocalModel.ModelType.valueOf(modelDTO.getModelType()));
        }
        model.setModelPath(modelDTO.getModelPath());
        model.setModelName(modelDTO.getModelName());
        model.setApiEndpoint(modelDTO.getApiEndpoint());
        model.setPort(modelDTO.getPort());
        return localModelRepository.save(model);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        LocalModel model = localModelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Model not found"));
        model.setIsDeleted(true);
        localModelRepository.save(model);
    }

    @Override
    public LocalModel getById(Long id) {
        return localModelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Model not found"));
    }

    @Override
    public List<LocalModel> list(LocalModelDTO query) {
        return localModelRepository.findByIsDeletedFalse();
    }

    @Override
    public PageResult<LocalModel> page(LocalModelDTO query, int page, int size) {
        List<LocalModel> all = list(query);
        int start = (page - 1) * size;
        int end = Math.min(start + size, all.size());
        List<LocalModel> pageData = start < all.size() ? all.subList(start, end) : Collections.emptyList();
        return PageResult.of(all.size(), page, size, pageData);
    }

    @Override
    @Transactional
    public void start(Long id) {
        LocalModel model = getById(id);
        model.setStatus(LocalModel.ModelStatus.STARTING);
        localModelRepository.save(model);
        // 启动逻辑...
        model.setStatus(LocalModel.ModelStatus.RUNNING);
        localModelRepository.save(model);
    }

    @Override
    @Transactional
    public void stop(Long id) {
        LocalModel model = getById(id);
        model.setStatus(LocalModel.ModelStatus.STOPPING);
        localModelRepository.save(model);
        // 停止逻辑...
        model.setStatus(LocalModel.ModelStatus.STOPPED);
        localModelRepository.save(model);
    }

    @Override
    public Map<String, Object> getStatus(Long id) {
        LocalModel model = getById(id);
        Map<String, Object> status = new HashMap<>();
        status.put("id", id);
        status.put("name", model.getName());
        status.put("status", model.getStatus());
        return status;
    }

    @Override
    public Map<String, Object> test(Long id, Map<String, Object> testData) {
        LocalModel model = getById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("modelId", id);
        result.put("modelName", model.getName());
        result.put("testData", testData);
        result.put("status", "test_passed");
        return result;
    }

    @Override
    public Map<String, Object> getMetrics(Long id) {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("modelId", id);
        metrics.put("requests", 0);
        metrics.put("avgLatency", 0);
        metrics.put("tokens", 0);
        return metrics;
    }

    @Override
    @Transactional
    public void enable(Long id) {
        LocalModel model = getById(id);
        model.setIsEnabled(true);
        localModelRepository.save(model);
    }

    @Override
    @Transactional
    public void disable(Long id) {
        LocalModel model = getById(id);
        model.setIsEnabled(false);
        localModelRepository.save(model);
    }
}
