package com.alibaba.ai.skill.controller;

import com.alibaba.ai.common.dto.PageResult;
import com.alibaba.ai.skill.dto.SkillDTO;
import com.alibaba.ai.skill.entity.Skill;
import com.alibaba.ai.skill.service.SkillService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/skills")
@RequiredArgsConstructor
public class SkillController {

    private final SkillService skillService;

    @PostMapping
    public Skill create(@RequestBody SkillDTO skillDTO) {
        return skillService.create(skillDTO);
    }

    @PutMapping("/{id}")
    public Skill update(@PathVariable Long id, @RequestBody SkillDTO skillDTO) {
        return skillService.update(id, skillDTO);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        skillService.delete(id);
    }

    @GetMapping("/{id}")
    public Skill getById(@PathVariable Long id) {
        return skillService.getById(id);
    }

    @GetMapping
    public List<Skill> list(SkillDTO query) {
        return skillService.list(query);
    }

    @PostMapping("/page")
    public PageResult<Skill> page(@RequestBody SkillDTO query, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        return skillService.page(query, page, size);
    }

    @PostMapping("/{id}/reload")
    public void hotReload(@PathVariable Long id) {
        skillService.hotReload(id);
    }

    @PostMapping("/{id}/execute")
    public Map<String, Object> execute(@PathVariable Long id, @RequestBody Map<String, Object> context) {
        return skillService.execute(id, context);
    }

    @PostMapping("/{id}/test")
    public void test(@PathVariable Long id, @RequestBody Map<String, Object> testData) {
        skillService.test(id, testData);
    }

    @PutMapping("/{id}/enable")
    public void enable(@PathVariable Long id) {
        skillService.enable(id);
    }

    @PutMapping("/{id}/disable")
    public void disable(@PathVariable Long id) {
        skillService.disable(id);
    }

    @GetMapping("/{id}/export")
    public String export(@PathVariable Long id) {
        return skillService.export(id);
    }

    @PostMapping("/import")
    public void importSkill(@RequestBody String skillData) {
        skillService.importSkill(skillData);
    }
}
