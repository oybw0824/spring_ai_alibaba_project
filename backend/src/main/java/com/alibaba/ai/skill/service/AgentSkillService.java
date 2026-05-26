package com.alibaba.ai.skill.service;

import com.alibaba.ai.common.dto.PageResult;
import com.alibaba.ai.skill.dto.AgentSkillDTO;
import com.alibaba.ai.skill.entity.AgentSkill;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Agent Skills 业务服务接口
 *
 * Spring AI Alibaba 1.1.2.0 Agent Skills 特性：
 * - 渐进式披露：系统提示只注入技能列表，模型按需加载完整内容
 * - 技能目录结构：skill-name/SKILL.md + references/ + examples/ + scripts/
 * - 技能注册表：FileSystemSkillRegistry / ClasspathSkillRegistry
 * - 技能绑定：工具与技能绑定，实现渐进式工具披露
 */
public interface AgentSkillService {

    AgentSkill createSkill(AgentSkillDTO skillDTO);

    AgentSkill updateSkill(Long id, AgentSkillDTO skillDTO);

    void deleteSkill(Long id);

    AgentSkill getSkillById(Long id);

    Optional<AgentSkill> getSkillByName(String name);

    List<AgentSkill> listSkills(AgentSkillDTO query);

    PageResult<AgentSkill> pageSkills(AgentSkillDTO query, int page, int size);

    String getSkillContent(String name);

    List<String> getSkillFiles(String name);

    String readSkillFile(String name, String filePath);

    void hotReloadSkill(Long id);

    void hotReloadAllSkills();

    Map<String, Object> validateSkill(AgentSkillDTO skillDTO);

    String exportSkill(Long id);

    AgentSkill importSkill(String skillData);

    List<Map<String, String>> getRegisteredSkills();

    Map<String, Object> testSkill(Long id, String testInput);

    void setSkillEnabled(Long id, boolean enabled);
}
