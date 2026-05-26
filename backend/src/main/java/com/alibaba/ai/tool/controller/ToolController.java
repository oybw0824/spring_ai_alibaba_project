package com.alibaba.ai.tool.controller;

import com.alibaba.ai.common.dto.PageResult;
import com.alibaba.ai.tool.dto.ToolDTO;
import com.alibaba.ai.tool.entity.Tool;
import com.alibaba.ai.tool.service.ToolService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tools")
@RequiredArgsConstructor
public class ToolController {

    private final ToolService toolService;

    @PostMapping
    public Tool create(@RequestBody ToolDTO toolDTO) {
        return toolService.create(toolDTO);
    }

    @PutMapping("/{id}")
    public Tool update(@PathVariable Long id, @RequestBody ToolDTO toolDTO) {
        return toolService.update(id, toolDTO);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        toolService.delete(id);
    }

    @GetMapping("/{id}")
    public Tool getById(@PathVariable Long id) {
        return toolService.getById(id);
    }

    @GetMapping
    public List<Tool> list(ToolDTO query) {
        return toolService.list(query);
    }

    @PostMapping("/page")
    public PageResult<Tool> page(@RequestBody ToolDTO query, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        return toolService.page(query, page, size);
    }

    @PostMapping("/{id}/bind")
    public void bind(@PathVariable Long id, @RequestBody Map<String, Object> bindInfo) {
        toolService.bind(id, bindInfo);
    }

    @PostMapping("/{id}/unbind")
    public void unbind(@PathVariable Long id) {
        toolService.unbind(id);
    }

    @PostMapping("/{id}/execute")
    public Map<String, Object> execute(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        return toolService.execute(id, params);
    }

    @PostMapping("/{id}/test")
    public Map<String, Object> test(@PathVariable Long id, @RequestBody Map<String, Object> testParams) {
        return toolService.test(id, testParams);
    }

    @GetMapping("/{id}/schema")
    public Map<String, Object> getSchema(@PathVariable Long id) {
        return toolService.getSchema(id);
    }

    @PutMapping("/{id}/enable")
    public void enable(@PathVariable Long id) {
        toolService.enable(id);
    }

    @PutMapping("/{id}/disable")
    public void disable(@PathVariable Long id) {
        toolService.disable(id);
    }
}
