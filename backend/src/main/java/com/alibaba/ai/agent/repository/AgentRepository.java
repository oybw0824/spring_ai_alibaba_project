package com.alibaba.ai.agent.repository;

import com.alibaba.ai.agent.entity.Agent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AgentRepository extends JpaRepository<Agent, Long> {

    List<Agent> findByIsDeletedFalse();

    List<Agent> findByStatusAndIsDeletedFalse(Agent.AgentStatus status);

    List<Agent> findByCreatedBy(Long createdBy);

    @Query("SELECT a FROM Agent a WHERE a.isDeleted = false " +
           "AND (:name IS NULL OR a.name LIKE %:name%) " +
           "AND (:status IS NULL OR a.status = :status)")
    List<Agent> findByConditions(@Param("name") String name, @Param("status") Agent.AgentStatus status);
}
