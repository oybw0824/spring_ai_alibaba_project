package com.alibaba.ai.skill.repository;

import com.alibaba.ai.skill.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    List<Skill> findByIsDeletedFalse();

    List<Skill> findByIsEnabledTrueAndIsDeletedFalse();

    List<Skill> findByCategory(String category);

    List<Skill> findByCreatedBy(Long createdBy);
}
