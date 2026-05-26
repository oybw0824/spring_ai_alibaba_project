package com.alibaba.ai.rag.service;

import com.alibaba.ai.common.dto.PageResult;
import com.alibaba.ai.rag.dto.RagKnowledgeDTO;
import com.alibaba.ai.rag.entity.RagKnowledge;

import java.util.List;
import java.util.Map;

public interface RagKnowledgeService {

    RagKnowledge create(RagKnowledgeDTO knowledgeDTO);

    RagKnowledge update(Long id, RagKnowledgeDTO knowledgeDTO);

    void delete(Long id);

    RagKnowledge getById(Long id);

    List<RagKnowledge> list(RagKnowledgeDTO query);

    PageResult<RagKnowledge> page(RagKnowledgeDTO query, int page, int size);

    void sync(Long id);

    void index(Long id);

    Map<String, Object> retrieve(Long id, Map<String, Object> query);

    void batchCreate(List<RagKnowledgeDTO> knowledgeList);

    void embed(Long id);
}
