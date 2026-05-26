package com.alibaba.ai.skill.service.impl;

import com.alibaba.ai.common.dto.PageResult;
import com.alibaba.ai.skill.dto.AgentSkillDTO;
import com.alibaba.ai.skill.entity.AgentSkill;
import com.alibaba.ai.skill.repository.AgentSkillRepository;
import com.alibaba.ai.skill.service.AgentSkillService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AgentSkillServiceImpl implements AgentSkillService {

    private final AgentSkillRepository agentSkillRepository;
    private final ObjectMapper objectMapper;

    private static final String SKILLS_BASE_PATH = "skills";

    @Override
    @Transactional
    public AgentSkill createSkill(AgentSkillDTO skillDTO) {
        // 验证技能数据
        validateSkillData(skillDTO);

        // 创建技能实体
        AgentSkill skill = new AgentSkill();
        
        // 设置技能名称（规范化：小写，下划线转连字符）
        String normalizedName = skillDTO.getName().toLowerCase().replace("_", "-");
        skill.setName(normalizedName);
        
        // 设置技能描述
        skill.setDescription(skillDTO.getDescription());
        
        // 设置技能类型
        skill.setSkillType(skillDTO.getSkillType() != null ?
                AgentSkill.SkillType.valueOf(skillDTO.getSkillType()) : AgentSkill.SkillType.CUSTOM);
        
        // 设置技能路径
        skill.setSkillPath(SKILLS_BASE_PATH + "/" + normalizedName);
        
        // 设置技能内容（生成或使用传入的内容）
        skill.setSkillContent(generateSkillContent(skillDTO));
        
        // 设置元数据
        skill.setMetadata(skillDTO.getMetadata());
        
        // 设置工具绑定
        skill.setToolBindings(skillDTO.getToolBindings());
        
        // 设置启用状态（默认为启用）
        skill.setIsEnabled(skillDTO.getIsEnabled() != null ? skillDTO.getIsEnabled() : true);
        
        // 设置热更新配置（默认开启）
        skill.setIsHotReload(skillDTO.getIsHotReload() != null ? skillDTO.getIsHotReload() : true);
        
        // 设置版本号（初始为1）
        skill.setVersion(1);

        // 创建文件系统中的技能目录和文件
        createSkillDirectory(normalizedName, skillDTO);

        // 保存到数据库
        AgentSkill savedSkill = agentSkillRepository.save(skill);
        log.info("技能创建成功: id={}, name={}, type={}", 
                savedSkill.getId(), savedSkill.getName(), savedSkill.getSkillType());
        
        return savedSkill;
    }

    @Override
    @Transactional
    public AgentSkill updateSkill(Long id, AgentSkillDTO skillDTO) {
        AgentSkill skill = agentSkillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("技能不存在: " + id));

        // 更新技能描述
        if (skillDTO.getDescription() != null) {
            skill.setDescription(skillDTO.getDescription());
        }
        
        // 更新技能类型
        if (skillDTO.getSkillType() != null) {
            skill.setSkillType(AgentSkill.SkillType.valueOf(skillDTO.getSkillType()));
        }
        
        // 更新技能内容（SKILL.md）
        if (skillDTO.getSkillContent() != null) {
            skill.setSkillContent(skillDTO.getSkillContent());
        }
        
        // 更新元数据
        if (skillDTO.getMetadata() != null) {
            skill.setMetadata(skillDTO.getMetadata());
        }
        
        // 更新工具绑定
        if (skillDTO.getToolBindings() != null) {
            skill.setToolBindings(skillDTO.getToolBindings());
        }
        
        // 更新启用状态
        if (skillDTO.getIsEnabled() != null) {
            skill.setIsEnabled(skillDTO.getIsEnabled());
        }
        
        // 更新热更新配置
        if (skillDTO.getIsHotReload() != null) {
            skill.setIsHotReload(skillDTO.getIsHotReload());
        }

        // 版本号自增
        skill.setVersion(skill.getVersion() + 1);
        
        // 更新文件系统中的技能文件
        updateSkillFiles(skill.getName(), skillDTO);

        // 保存到数据库
        AgentSkill updatedSkill = agentSkillRepository.save(skill);
        log.info("技能更新成功: id={}, name={}, version={}", 
                updatedSkill.getId(), updatedSkill.getName(), updatedSkill.getVersion());
        
        return updatedSkill;
    }

    @Override
    @Transactional
    public void deleteSkill(Long id) {
        AgentSkill skill = agentSkillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("技能不存在: " + id));

        skill.setIsDeleted(true);
        agentSkillRepository.save(skill);
        deleteSkillDirectory(skill.getName());
    }

    @Override
    public AgentSkill getSkillById(Long id) {
        return agentSkillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("技能不存在: " + id));
    }

    @Override
    public Optional<AgentSkill> getSkillByName(String name) {
        return agentSkillRepository.findByNameAndIsDeletedFalse(name);
    }

    @Override
    public List<AgentSkill> listSkills(AgentSkillDTO query) {
        AgentSkill.SkillType skillType = null;
        if (query.getSkillType() != null) {
            skillType = AgentSkill.SkillType.valueOf(query.getSkillType());
        }

        return agentSkillRepository.findByConditions(
                query.getName(),
                query.getDescription(),
                skillType,
                query.getIsEnabled()
        );
    }

    @Override
    public PageResult<AgentSkill> pageSkills(AgentSkillDTO query, int page, int size) {
        List<AgentSkill> allSkills = listSkills(query);
        int start = (page - 1) * size;
        int end = Math.min(start + size, allSkills.size());

        List<AgentSkill> pageData = start < allSkills.size() ?
                allSkills.subList(start, end) : Collections.emptyList();

        return PageResult.of(allSkills.size(), page, size, pageData);
    }

    @Override
    public String getSkillContent(String name) {
        return agentSkillRepository.findByNameAndIsDeletedFalse(name)
                .map(AgentSkill::getSkillContent)
                .orElseGet(() -> readSkillContentFromFile(name));
    }

    @Override
    public List<String> getSkillFiles(String name) {
        List<String> files = new ArrayList<>();
        Path skillPath = Paths.get(SKILLS_BASE_PATH, name);

        if (Files.exists(skillPath) && Files.isDirectory(skillPath)) {
            try {
                Files.walk(skillPath)
                        .filter(Files::isRegularFile)
                        .forEach(path -> {
                            String relativePath = skillPath.relativize(path).toString();
                            files.add(relativePath);
                        });
            } catch (IOException e) {
                log.error("读取技能文件列表失败: {}", name, e);
            }
        }

        return files;
    }

    @Override
    public String readSkillFile(String name, String filePath) {
        Path fullPath = Paths.get(SKILLS_BASE_PATH, name, filePath);

        try {
            if (Files.exists(fullPath)) {
                return Files.readString(fullPath, StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            log.error("读取技能文件失败: {} / {}", name, filePath, e);
        }

        return null;
    }

    @Override
    @Transactional
    public void hotReloadSkill(Long id) {
        AgentSkill skill = getSkillById(id);
        log.info("热更新技能: {} (版本 {} -> {})", skill.getName(), skill.getVersion(), skill.getVersion() + 1);

        String content = readSkillContentFromFile(skill.getName());
        if (content != null) {
            skill.setSkillContent(content);
            skill.setVersion(skill.getVersion() + 1);
            agentSkillRepository.save(skill);
        }

        log.info("技能热更新完成: {}", skill.getName());
    }

    @Override
    @Transactional
    public void hotReloadAllSkills() {
        List<AgentSkill> skills = agentSkillRepository.findByIsEnabledTrueAndIsDeletedFalse();
        for (AgentSkill skill : skills) {
            hotReloadSkill(skill.getId());
        }
        log.info("全部技能热更新完成，共 {} 个技能", skills.size());
    }

    @Override
    public Map<String, Object> validateSkill(AgentSkillDTO skillDTO) {
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        if (skillDTO.getName() == null || skillDTO.getName().isBlank()) {
            errors.add("技能名称不能为空");
        } else {
            String name = skillDTO.getName().toLowerCase();
            if (!name.matches("^[a-z0-9-]+$")) {
                errors.add("技能名称只能包含小写字母、数字和连字符");
            }
            if (name.length() > 64) {
                errors.add("技能名称最长64字符");
            }
        }

        if (skillDTO.getDescription() == null || skillDTO.getDescription().isBlank()) {
            warnings.add("建议提供技能描述");
        }

        result.put("valid", errors.isEmpty());
        result.put("errors", errors);
        result.put("warnings", warnings);

        return result;
    }

    @Override
    public String exportSkill(Long id) {
        AgentSkill skill = getSkillById(id);

        Map<String, Object> exportData = new HashMap<>();
        exportData.put("name", skill.getName());
        exportData.put("description", skill.getDescription());
        exportData.put("skillType", skill.getSkillType());
        exportData.put("skillContent", skill.getSkillContent());
        exportData.put("metadata", skill.getMetadata());
        exportData.put("toolBindings", skill.getToolBindings());
        exportData.put("version", skill.getVersion());

        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(exportData);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("导出技能失败", e);
        }
    }

    @Override
    @Transactional
    public AgentSkill importSkill(String skillData) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> data = objectMapper.readValue(skillData, Map.class);

            AgentSkillDTO dto = new AgentSkillDTO();
            dto.setName((String) data.get("name"));
            dto.setDescription((String) data.get("description"));
            dto.setSkillType((String) data.get("skillType"));
            dto.setSkillContent((String) data.get("skillContent"));

            Optional<AgentSkill> existing = getSkillByName(dto.getName());
            if (existing.isPresent()) {
                return updateSkill(existing.get().getId(), dto);
            }

            return createSkill(dto);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("解析技能数据失败", e);
        }
    }

    @Override
    public List<Map<String, String>> getRegisteredSkills() {
        List<AgentSkill> skills = agentSkillRepository.findByIsEnabledTrueAndIsDeletedFalse();
        List<Map<String, String>> result = new ArrayList<>();

        for (AgentSkill skill : skills) {
            Map<String, String> skillInfo = new HashMap<>();
            skillInfo.put("name", skill.getName());
            skillInfo.put("description", skill.getDescription());
            skillInfo.put("skillPath", skill.getSkillPath());
            result.add(skillInfo);
        }

        return result;
    }

    @Override
    public Map<String, Object> testSkill(Long id, String testInput) {
        Map<String, Object> result = new HashMap<>();
        AgentSkill skill = getSkillById(id);

        result.put("skillName", skill.getName());
        result.put("testInput", testInput);
        result.put("skillContent", skill.getSkillContent());
        result.put("status", "ready");

        return result;
    }

    @Override
    @Transactional
    public void setSkillEnabled(Long id, boolean enabled) {
        AgentSkill skill = getSkillById(id);
        skill.setIsEnabled(enabled);
        agentSkillRepository.save(skill);
    }

    private String generateSkillContent(AgentSkillDTO dto) {
        if (dto.getSkillContent() != null && !dto.getSkillContent().isBlank()) {
            return dto.getSkillContent();
        }

        StringBuilder content = new StringBuilder();
        content.append("---\n");
        content.append("name: ").append(dto.getName().toLowerCase()).append("\n");
        content.append("description: ").append(dto.getDescription() != null ? dto.getDescription() : "").append("\n");
        content.append("---\n\n");
        content.append("# ").append(dto.getName()).append("\n\n");
        content.append(dto.getDescription() != null ? dto.getDescription() : "技能说明");
        content.append("\n");

        return content.toString();
    }

    private void createSkillDirectory(String name, AgentSkillDTO dto) {
        Path skillPath = Paths.get(SKILLS_BASE_PATH, name);

        try {
            Files.createDirectories(skillPath);
            Files.createDirectories(skillPath.resolve("references"));
            Files.createDirectories(skillPath.resolve("examples"));
            Files.createDirectories(skillPath.resolve("scripts"));

            String content = generateSkillContent(dto);
            Files.writeString(skillPath.resolve("SKILL.md"), content, StandardCharsets.UTF_8);

            if (dto.getFiles() != null) {
                for (AgentSkillDTO.SkillFile file : dto.getFiles()) {
                    Path filePath = skillPath.resolve(file.getPath());
                    Files.createDirectories(filePath.getParent());
                    Files.writeString(filePath, file.getContent() != null ? file.getContent() : "", StandardCharsets.UTF_8);
                }
            }

            log.info("创建技能目录: {}", skillPath);
        } catch (IOException e) {
            log.error("创建技能目录失败: {}", skillPath, e);
            throw new RuntimeException("创建技能目录失败: " + skillPath, e);
        }
    }

    private void updateSkillFiles(String name, AgentSkillDTO dto) {
        if (dto.getSkillContent() != null) {
            Path skillPath = Paths.get(SKILLS_BASE_PATH, name);
            try {
                Files.writeString(skillPath.resolve("SKILL.md"), dto.getSkillContent(), StandardCharsets.UTF_8);
            } catch (IOException e) {
                log.error("更新技能文件失败: {}", name, e);
            }
        }
    }

    private void deleteSkillDirectory(String name) {
        Path skillPath = Paths.get(SKILLS_BASE_PATH, name);

        try {
            if (Files.exists(skillPath)) {
                Files.walk(skillPath)
                        .sorted((a, b) -> -a.compareTo(b))
                        .forEach(path -> {
                            try {
                                Files.delete(path);
                            } catch (IOException e) {
                                log.error("删除技能文件失败: {}", path, e);
                            }
                        });
                log.info("删除技能目录: {}", skillPath);
            }
        } catch (IOException e) {
            log.error("删除技能目录失败: {}", skillPath, e);
        }
    }

    private String readSkillContentFromFile(String name) {
        Path skillPath = Paths.get(SKILLS_BASE_PATH, name, "SKILL.md");

        try {
            if (Files.exists(skillPath)) {
                return Files.readString(skillPath, StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            log.error("读取技能内容失败: {}", name, e);
        }

        return null;
    }

    private void validateSkillData(AgentSkillDTO dto) {
        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new IllegalArgumentException("技能名称不能为空");
        }

        String name = dto.getName().toLowerCase();
        if (!name.matches("^[a-z0-9-]+$")) {
            throw new IllegalArgumentException("技能名称只能包含小写字母、数字和连字符");
        }

        if (agentSkillRepository.findByNameAndIsDeletedFalse(name).isPresent()) {
            throw new IllegalArgumentException("技能名称已存在: " + name);
        }
    }
}
