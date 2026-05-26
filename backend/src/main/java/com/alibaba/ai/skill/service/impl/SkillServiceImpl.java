package com.alibaba.ai.skill.service.impl;

import com.alibaba.ai.common.dto.PageResult;
import com.alibaba.ai.skill.dto.SkillDTO;
import com.alibaba.ai.skill.entity.Skill;
import com.alibaba.ai.skill.repository.SkillRepository;
import com.alibaba.ai.skill.service.SkillService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public Skill create(SkillDTO skillDTO) {
        Skill skill = new Skill();
        skill.setName(skillDTO.getName());
        skill.setDescription(skillDTO.getDescription());
        skill.setCategory(skillDTO.getCategory());
        skill.setTags(skillDTO.getTags());
        if (skillDTO.getSkillType() != null) {
            skill.setSkillType(Skill.SkillType.valueOf(skillDTO.getSkillType()));
        }
        if (skillDTO.getExecutionMode() != null) {
            skill.setExecutionMode(Skill.ExecutionMode.valueOf(skillDTO.getExecutionMode()));
        }
        try {
            skill.setSkillConfig(objectMapper.writeValueAsString(skillDTO.getSkillConfig()));
            skill.setBusinessRules(objectMapper.writeValueAsString(skillDTO.getBusinessRules()));
        } catch (JsonProcessingException e) {
            skill.setSkillConfig("{}");
            skill.setBusinessRules("{}");
        }
        return skillRepository.save(skill);
    }

    @Override
    @Transactional
    public Skill update(Long id, SkillDTO skillDTO) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Skill not found"));
        skill.setName(skillDTO.getName());
        skill.setDescription(skillDTO.getDescription());
        skill.setCategory(skillDTO.getCategory());
        skill.setTags(skillDTO.getTags());
        if (skillDTO.getSkillType() != null) {
            skill.setSkillType(Skill.SkillType.valueOf(skillDTO.getSkillType()));
        }
        if (skillDTO.getExecutionMode() != null) {
            skill.setExecutionMode(Skill.ExecutionMode.valueOf(skillDTO.getExecutionMode()));
        }
        skill.setVersion(skill.getVersion() + 1);
        return skillRepository.save(skill);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Skill not found"));
        skill.setIsDeleted(true);
        skillRepository.save(skill);
    }

    @Override
    public Skill getById(Long id) {
        return skillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Skill not found"));
    }

    @Override
    public List<Skill> list(SkillDTO query) {
        return skillRepository.findByIsDeletedFalse();
    }

    @Override
    public PageResult<Skill> page(SkillDTO query, int page, int size) {
        List<Skill> all = list(query);
        int start = (page - 1) * size;
        int end = Math.min(start + size, all.size());
        List<Skill> pageData = start < all.size() ? all.subList(start, end) : Collections.emptyList();
        return PageResult.of(all.size(), page, size, pageData);
    }

    @Override
    @Transactional
    public void hotReload(Long id) {
        Skill skill = getById(id);
        skill.setVersion(skill.getVersion() + 1);
        skill.setIsHotLoad(true);
        skillRepository.save(skill);
    }

    @Override
    public Map<String, Object> execute(Long id, Map<String, Object> context) {
        Skill skill = getById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("skillId", id);
        result.put("skillName", skill.getName());
        result.put("context", context);
        result.put("status", "executed");
        return result;
    }

    @Override
    public void test(Long id, Map<String, Object> testData) {
        // 测试逻辑
    }

    @Override
    @Transactional
    public void enable(Long id) {
        Skill skill = getById(id);
        skill.setIsEnabled(true);
        skillRepository.save(skill);
    }

    @Override
    @Transactional
    public void disable(Long id) {
        Skill skill = getById(id);
        skill.setIsEnabled(false);
        skillRepository.save(skill);
    }

    @Override
    public String export(Long id) {
        Skill skill = getById(id);
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(skill);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Export failed", e);
        }
    }

    @Override
    @Transactional
    public void importSkill(String skillData) {
        try {
            Skill skill = objectMapper.readValue(skillData, Skill.class);
            skill.setId(null);
            skill.setIsDeleted(false);
            skillRepository.save(skill);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Import failed", e);
        }
    }
}
