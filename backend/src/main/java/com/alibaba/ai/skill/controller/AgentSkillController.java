package com.alibaba.ai.skill.controller;

import com.alibaba.ai.common.dto.PageResult;
import com.alibaba.ai.skill.dto.AgentSkillDTO;
import com.alibaba.ai.skill.entity.AgentSkill;
import com.alibaba.ai.skill.service.AgentSkillService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Agent Skills REST Controller
 *
 * Spring AI Alibaba 1.1.2.0 Agent Skills API
 *
 * 技能管理 - 支持：
 * - 技能的完整生命周期管理
 * - SKILL.md 内容管理
 * - 技能目录结构管理
 * - 热更新
 * - 导入/导出
 */
@RestController
@RequestMapping("/api/agent-skills")
@RequiredArgsConstructor
public class AgentSkillController {

    private final AgentSkillService agentSkillService;

    @PostMapping
    public AgentSkill createSkill(@RequestBody AgentSkillDTO skillDTO) {
        return agentSkillService.createSkill(skillDTO);
    }

    @PutMapping("/{id}")
    public AgentSkill updateSkill(@PathVariable Long id, @RequestBody AgentSkillDTO skillDTO) {
        return agentSkillService.updateSkill(id, skillDTO);
    }

    @DeleteMapping("/{id}")
    public void deleteSkill(@PathVariable Long id) {
        agentSkillService.deleteSkill(id);
    }

    @GetMapping("/{id}")
    public AgentSkill getSkillById(@PathVariable Long id) {
        return agentSkillService.getSkillById(id);
    }

    @GetMapping("/name/{name}")
    public AgentSkill getSkillByName(@PathVariable String name) {
        return agentSkillService.getSkillByName(name)
                .orElseThrow(() -> new RuntimeException("技能不存在: " + name));
    }

    @GetMapping
    public List<AgentSkill> listSkills(AgentSkillDTO query) {
        return agentSkillService.listSkills(query);
    }

    @PostMapping("/page")
    public PageResult<AgentSkill> pageSkills(@RequestBody AgentSkillDTO query, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        return agentSkillService.pageSkills(query, page, size);
    }

    @GetMapping("/{name}/content")
    public String getSkillContent(@PathVariable String name) {
        return agentSkillService.getSkillContent(name);
    }

    @GetMapping("/{name}/files")
    public List<String> getSkillFiles(@PathVariable String name) {
        return agentSkillService.getSkillFiles(name);
    }

    @GetMapping("/{name}/files/**")
    public String readSkillFile(@PathVariable String name) {
        return agentSkillService.readSkillFile(name, "");
    }

    @PostMapping("/{id}/reload")
    public void hotReloadSkill(@PathVariable Long id) {
        agentSkillService.hotReloadSkill(id);
    }

    @PostMapping("/reload-all")
    public void hotReloadAllSkills() {
        agentSkillService.hotReloadAllSkills();
    }

    @PostMapping("/validate")
    public Map<String, Object> validateSkill(@RequestBody AgentSkillDTO skillDTO) {
        return agentSkillService.validateSkill(skillDTO);
    }

    @GetMapping("/{id}/export")
    public String exportSkill(@PathVariable Long id) {
        return agentSkillService.exportSkill(id);
    }

    @PostMapping("/import")
    public AgentSkill importSkill(@RequestBody String skillData) {
        return agentSkillService.importSkill(skillData);
    }

    @GetMapping("/registered")
    public List<Map<String, String>> getRegisteredSkills() {
        return agentSkillService.getRegisteredSkills();
    }

    @PostMapping("/{id}/test")
    public Map<String, Object> testSkill(@PathVariable Long id, @RequestBody Map<String, String> request) {
        return agentSkillService.testSkill(id, request.get("testInput"));
    }

    @PutMapping("/{id}/enabled")
    public void setSkillEnabled(@PathVariable Long id, @RequestParam boolean enabled) {
        agentSkillService.setSkillEnabled(id, enabled);
    }
}
