package com.alibaba.ai.skill.repository;

import com.alibaba.ai.skill.entity.AgentSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AgentSkillRepository extends JpaRepository<AgentSkill, Long> {

    List<AgentSkill> findByIsDeletedFalse();

    List<AgentSkill> findByIsEnabledTrueAndIsDeletedFalse();

    Optional<AgentSkill> findByNameAndIsDeletedFalse(String name);

    List<AgentSkill> findBySkillTypeAndIsDeletedFalse(AgentSkill.SkillType skillType);

    @Query("SELECT s FROM AgentSkill s WHERE s.isDeleted = false " +
           "AND (:name IS NULL OR s.name LIKE %:name%) " +
           "AND (:description IS NULL OR s.description LIKE %:description%) " +
           "AND (:skillType IS NULL OR s.skillType = :skillType) " +
           "AND (:isEnabled IS NULL OR s.isEnabled = :isEnabled)")
    List<AgentSkill> findByConditions(
            @Param("name") String name,
            @Param("description") String description,
            @Param("skillType") AgentSkill.SkillType skillType,
            @Param("isEnabled") Boolean isEnabled);

    long countByIsEnabledTrueAndIsDeletedFalse();
}
