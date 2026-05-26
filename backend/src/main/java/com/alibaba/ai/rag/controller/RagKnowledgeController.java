package com.alibaba.ai.rag.controller;

import com.alibaba.ai.common.dto.PageResult;
import com.alibaba.ai.rag.dto.RagKnowledgeDTO;
import com.alibaba.ai.rag.entity.RagKnowledge;
import com.alibaba.ai.rag.service.RagKnowledgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rag")
@RequiredArgsConstructor
public class RagKnowledgeController {

    private final RagKnowledgeService ragKnowledgeService;

    @PostMapping("/knowledge")
    public RagKnowledge create(@RequestBody RagKnowledgeDTO knowledgeDTO) {
        return ragKnowledgeService.create(knowledgeDTO);
    }

    @PutMapping("/knowledge/{id}")
    public RagKnowledge update(@PathVariable Long id, @RequestBody RagKnowledgeDTO knowledgeDTO) {
        return ragKnowledgeService.update(id, knowledgeDTO);
    }

    @DeleteMapping("/knowledge/{id}")
    public void delete(@PathVariable Long id) {
        ragKnowledgeService.delete(id);
    }

    @GetMapping("/knowledge/{id}")
    public RagKnowledge getById(@PathVariable Long id) {
        return ragKnowledgeService.getById(id);
    }

    @GetMapping("/knowledge")
    public List<RagKnowledge> list(RagKnowledgeDTO query) {
        return ragKnowledgeService.list(query);
    }

    @PostMapping("/knowledge/page")
    public PageResult<RagKnowledge> page(@RequestBody RagKnowledgeDTO query, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        return ragKnowledgeService.page(query, page, size);
    }

    @PostMapping("/knowledge/{id}/sync")
    public void sync(@PathVariable Long id) {
        ragKnowledgeService.sync(id);
    }

    @PostMapping("/knowledge/{id}/index")
    public void index(@PathVariable Long id) {
        ragKnowledgeService.index(id);
    }

    @PostMapping("/knowledge/{id}/retrieve")
    public Map<String, Object> retrieve(@PathVariable Long id, @RequestBody Map<String, Object> query) {
        return ragKnowledgeService.retrieve(id, query);
    }

    @PostMapping("/knowledge/batch")
    public void batchCreate(@RequestBody List<RagKnowledgeDTO> knowledgeList) {
        ragKnowledgeService.batchCreate(knowledgeList);
    }

    @PostMapping("/knowledge/{id}/embed")
    public void embed(@PathVariable Long id) {
        ragKnowledgeService.embed(id);
    }
}
