package com.alibaba.ai.rag.service.impl;

import com.alibaba.ai.common.dto.PageResult;
import com.alibaba.ai.rag.dto.RagKnowledgeDTO;
import com.alibaba.ai.rag.entity.RagKnowledge;
import com.alibaba.ai.rag.repository.RagKnowledgeRepository;
import com.alibaba.ai.rag.service.RagKnowledgeService;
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
public class RagKnowledgeServiceImpl implements RagKnowledgeService {

    private final RagKnowledgeRepository ragKnowledgeRepository;

    @Override
    @Transactional
    public RagKnowledge create(RagKnowledgeDTO knowledgeDTO) {
        RagKnowledge knowledge = new RagKnowledge();
        knowledge.setTitle(knowledgeDTO.getTitle());
        knowledge.setContent(knowledgeDTO.getContent());
        if (knowledgeDTO.getKnowledgeType() != null) {
            knowledge.setKnowledgeType(RagKnowledge.KnowledgeType.valueOf(knowledgeDTO.getKnowledgeType()));
        }
        if (knowledgeDTO.getSourceType() != null) {
            knowledge.setSourceType(RagKnowledge.SourceType.valueOf(knowledgeDTO.getSourceType()));
        }
        knowledge.setSourceUrl(knowledgeDTO.getSourceUrl());
        knowledge.setCategory(knowledgeDTO.getCategory());
        knowledge.setTags(knowledgeDTO.getTags());
        return ragKnowledgeRepository.save(knowledge);
    }

    @Override
    @Transactional
    public RagKnowledge update(Long id, RagKnowledgeDTO knowledgeDTO) {
        RagKnowledge knowledge = ragKnowledgeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Knowledge not found"));
        knowledge.setTitle(knowledgeDTO.getTitle());
        knowledge.setContent(knowledgeDTO.getContent());
        if (knowledgeDTO.getKnowledgeType() != null) {
            knowledge.setKnowledgeType(RagKnowledge.KnowledgeType.valueOf(knowledgeDTO.getKnowledgeType()));
        }
        knowledge.setCategory(knowledgeDTO.getCategory());
        knowledge.setTags(knowledgeDTO.getTags());
        return ragKnowledgeRepository.save(knowledge);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        RagKnowledge knowledge = ragKnowledgeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Knowledge not found"));
        knowledge.setIsDeleted(true);
        ragKnowledgeRepository.save(knowledge);
    }

    @Override
    public RagKnowledge getById(Long id) {
        return ragKnowledgeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Knowledge not found"));
    }

    @Override
    public List<RagKnowledge> list(RagKnowledgeDTO query) {
        return ragKnowledgeRepository.findByIsDeletedFalse();
    }

    @Override
    public PageResult<RagKnowledge> page(RagKnowledgeDTO query, int page, int size) {
        List<RagKnowledge> all = list(query);
        int start = (page - 1) * size;
        int end = Math.min(start + size, all.size());
        List<RagKnowledge> pageData = start < all.size() ? all.subList(start, end) : Collections.emptyList();
        return PageResult.of(all.size(), page, size, pageData);
    }

    @Override
    @Transactional
    public void sync(Long id) {
        RagKnowledge knowledge = getById(id);
        // 同步逻辑
    }

    @Override
    @Transactional
    public void index(Long id) {
        RagKnowledge knowledge = getById(id);
        knowledge.setIsIndexed(true);
        ragKnowledgeRepository.save(knowledge);
    }

    @Override
    public Map<String, Object> retrieve(Long id, Map<String, Object> query) {
        RagKnowledge knowledge = getById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("knowledgeId", id);
        result.put("title", knowledge.getTitle());
        result.put("content", knowledge.getContent());
        result.put("query", query);
        return result;
    }

    @Override
    @Transactional
    public void batchCreate(List<RagKnowledgeDTO> knowledgeList) {
        List<RagKnowledge> knowledges = knowledgeList.stream()
                .map(dto -> {
                    RagKnowledge k = new RagKnowledge();
                    k.setTitle(dto.getTitle());
                    k.setContent(dto.getContent());
                    k.setCategory(dto.getCategory());
                    return k;
                })
                .collect(Collectors.toList());
        ragKnowledgeRepository.saveAll(knowledges);
    }

    @Override
    @Transactional
    public void embed(Long id) {
        RagKnowledge knowledge = getById(id);
        // 向量化逻辑
    }
}
