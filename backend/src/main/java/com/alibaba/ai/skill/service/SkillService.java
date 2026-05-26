package com.alibaba.ai.skill.service;

import com.alibaba.ai.common.dto.PageResult;
import com.alibaba.ai.skill.dto.SkillDTO;
import com.alibaba.ai.skill.entity.Skill;

import java.util.List;
import java.util.Map;

public interface SkillService {

    Skill create(SkillDTO skillDTO);

    Skill update(Long id, SkillDTO skillDTO);

    void delete(Long id);

    Skill getById(Long id);

    List<Skill> list(SkillDTO query);

    PageResult<Skill> page(SkillDTO query, int page, int size);

    void hotReload(Long id);

    Map<String, Object> execute(Long id, Map<String, Object> context);

    void test(Long id, Map<String, Object> testData);

    void enable(Long id);

    void disable(Long id);

    String export(Long id);

    void importSkill(String skillData);
}
