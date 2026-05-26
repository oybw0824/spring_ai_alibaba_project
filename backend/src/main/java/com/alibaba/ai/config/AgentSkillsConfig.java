package com.alibaba.ai.config;

import org.springframework.context.annotation.Configuration;

/**
 * Agent Skills 配置 - Spring AI Alibaba 1.1.2.0
 *
 * 集成 Agent Skills 能力，支持：
 * - 技能注册表管理 (FileSystemSkillRegistry / ClasspathSkillRegistry)
 * - SkillsAgentHook 自动注入技能列表到系统提示
 * - 渐进式披露 - 模型按需加载完整技能内容
 *
 * 注意：Spring AI Alibaba 1.1.2.0 的 Agent Skills 功能可能需要额外的依赖或配置
 * 当前版本暂时禁用，待依赖确认后启用
 */
@Configuration
public class AgentSkillsConfig {

    // 暂时禁用 Agent Skills Bean 配置
    // 待 Spring AI Alibaba 1.1.2.0 依赖确认后启用

    /*
    @Bean
    public SkillRegistry fileSystemSkillRegistry() {
        return FileSystemSkillRegistry.builder()
                .projectSkillsDirectory("skills")
                .userSkillsDirectory("~/.saa/skills")
                .build();
    }

    @Bean
    public SkillsAgentHook skillsAgentHook(SkillRegistry skillRegistry) {
        return SkillsAgentHook.builder()
                .skillRegistry(skillRegistry)
                .build();
    }

    @Bean
    public ReactAgent skillsAgent(
            ChatModel chatModel,
            SkillRegistry skillRegistry,
            SkillsAgentHook skillsAgentHook) {

        return ReactAgent.builder()
                .name("skills-agent")
                .model(chatModel)
                .saver(new MemorySaver())
                .hooks(java.util.List.of(skillsAgentHook))
                .enableLogging(true)
                .build();
    }
    */
}