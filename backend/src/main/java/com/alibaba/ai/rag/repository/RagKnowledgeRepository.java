package com.alibaba.ai.rag.repository;

import com.alibaba.ai.rag.entity.RagKnowledge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RagKnowledgeRepository extends JpaRepository<RagKnowledge, Long> {

    List<RagKnowledge> findByIsDeletedFalse();

    List<RagKnowledge> findByIsIndexedTrueAndIsDeletedFalse();

    List<RagKnowledge> findByCategory(String category);

    List<RagKnowledge> findByKnowledgeType(RagKnowledge.KnowledgeType knowledgeType);
}
