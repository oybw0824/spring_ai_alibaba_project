package com.alibaba.ai.model.controller;

import com.alibaba.ai.common.dto.PageResult;
import com.alibaba.ai.model.dto.LocalModelDTO;
import com.alibaba.ai.model.entity.LocalModel;
import com.alibaba.ai.model.service.LocalModelService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/models")
@RequiredArgsConstructor
public class LocalModelController {

    private final LocalModelService localModelService;

    @PostMapping
    public LocalModel create(@RequestBody LocalModelDTO modelDTO) {
        return localModelService.create(modelDTO);
    }

    @PutMapping("/{id}")
    public LocalModel update(@PathVariable Long id, @RequestBody LocalModelDTO modelDTO) {
        return localModelService.update(id, modelDTO);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        localModelService.delete(id);
    }

    @GetMapping("/{id}")
    public LocalModel getById(@PathVariable Long id) {
        return localModelService.getById(id);
    }

    @GetMapping
    public List<LocalModel> list(LocalModelDTO query) {
        return localModelService.list(query);
    }

    @PostMapping("/page")
    public PageResult<LocalModel> page(@RequestBody LocalModelDTO query, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        return localModelService.page(query, page, size);
    }

    @PostMapping("/{id}/start")
    public void start(@PathVariable Long id) {
        localModelService.start(id);
    }

    @PostMapping("/{id}/stop")
    public void stop(@PathVariable Long id) {
        localModelService.stop(id);
    }

    @GetMapping("/{id}/status")
    public Map<String, Object> getStatus(@PathVariable Long id) {
        return localModelService.getStatus(id);
    }

    @PostMapping("/{id}/test")
    public Map<String, Object> test(@PathVariable Long id, @RequestBody Map<String, Object> testData) {
        return localModelService.test(id, testData);
    }

    @GetMapping("/{id}/metrics")
    public Map<String, Object> getMetrics(@PathVariable Long id) {
        return localModelService.getMetrics(id);
    }

    @PutMapping("/{id}/enable")
    public void enable(@PathVariable Long id) {
        localModelService.enable(id);
    }

    @PutMapping("/{id}/disable")
    public void disable(@PathVariable Long id) {
        localModelService.disable(id);
    }
}
