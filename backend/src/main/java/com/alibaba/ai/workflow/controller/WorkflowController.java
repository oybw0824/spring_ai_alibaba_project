package com.alibaba.ai.workflow.controller;

import com.alibaba.ai.workflow.factory.WorkflowFactory;
import com.alibaba.ai.workflow.factory.WorkflowFactory.Workflow;
import com.alibaba.ai.workflow.factory.WorkflowFactory.WorkflowConfig;
import com.alibaba.ai.workflow.factory.WorkflowFactory.WorkflowResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 工作流控制器
 * 使用工厂模式创建和执行工作流
 */
@Slf4j
@RestController
@RequestMapping("/api/workflow")
@RequiredArgsConstructor
public class WorkflowController {

    private final ChatClient.Builder chatClientBuilder;

    /**
     * 执行条件分支工作流
     */
    @PostMapping("/execute/conditional")
    public ResponseEntity<WorkflowResult> executeConditionalWorkflow(@RequestBody Map<String, String> request) {
        String query = request.get("query");
        log.info("执行条件分支工作流: {}", query);

        if (query == null || query.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        Workflow workflow = WorkflowFactory.createConditionalWorkflow(chatClientBuilder);
        WorkflowResult result = workflow.execute(query);
        return ResponseEntity.ok(result);
    }

    /**
     * 执行顺序工作流
     */
    @PostMapping("/execute/sequential")
    public ResponseEntity<WorkflowResult> executeSequentialWorkflow(@RequestBody Map<String, Object> request) {
        String input = (String) request.get("input");
        @SuppressWarnings("unchecked")
        List<String> prompts = (List<String>) request.get("prompts");
        
        log.info("执行顺序工作流: {}", input);

        if (input == null || prompts == null || prompts.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        Workflow workflow = WorkflowFactory.createSequentialWorkflow(prompts, chatClientBuilder);
        WorkflowResult result = workflow.execute(input);
        return ResponseEntity.ok(result);
    }

    /**
     * 执行简单问答工作流
     */
    @PostMapping("/execute/simple")
    public ResponseEntity<WorkflowResult> executeSimpleWorkflow(@RequestBody Map<String, String> request) {
        String query = request.get("query");
        String systemPrompt = request.get("systemPrompt");
        
        log.info("执行简单问答工作流: {}", query);

        if (query == null || systemPrompt == null) {
            return ResponseEntity.badRequest().build();
        }

        Workflow workflow = WorkflowFactory.createSimpleWorkflow(systemPrompt, chatClientBuilder);
        WorkflowResult result = workflow.execute(query);
        return ResponseEntity.ok(result);
    }

    /**
     * 执行自定义配置的工作流
     */
    @PostMapping("/execute/custom")
    public ResponseEntity<WorkflowResult> executeCustomWorkflow(@RequestBody Map<String, Object> request) {
        String input = (String) request.get("input");
        
        log.info("执行自定义工作流: {}", input);

        if (input == null) {
            return ResponseEntity.badRequest().build();
        }

        // 构建自定义配置
        WorkflowConfig config = WorkflowConfig.builder()
            .addNode(WorkflowFactory.NodeConfig.agent("custom_agent", 
                "你是一个智能助手，请回答用户的问题。"))
            .addEdge("custom_agent", WorkflowConfig.END)
            .startNode("custom_agent")
            .build();

        Workflow workflow = WorkflowFactory.create(config, chatClientBuilder);
        WorkflowResult result = workflow.execute(input);
        return ResponseEntity.ok(result);
    }

    /**
     * 获取可用的工作流模板
     */
    @GetMapping("/templates")
    public ResponseEntity<Map<String, Object>> getTemplates() {
        Map<String, Object> templates = new HashMap<>();
        templates.put("conditional", "条件分支工作流 - 根据分类结果执行不同的 Agent");
        templates.put("sequential", "顺序工作流 - 按顺序执行多个 Agent");
        templates.put("simple", "简单问答工作流 - 单个 Agent 问答");
        templates.put("custom", "自定义工作流 - 根据配置动态创建");
        return ResponseEntity.ok(templates);
    }

    /**
     * 测试工作流
     */
    @GetMapping("/test")
    public ResponseEntity<Map<String, Object>> testWorkflow() {
        Map<String, Object> result = new HashMap<>();
        
        // 测试条件分支工作流
        Workflow workflow = WorkflowFactory.createConditionalWorkflow(chatClientBuilder);
        
        WorkflowResult dataResult = workflow.execute("计算 25 * 4 + 18");
        result.put("data_analysis_test", Map.of(
            "query", "计算 25 * 4 + 18",
            "output", dataResult.getString("output"),
            "success", true
        ));

        WorkflowResult docResult = workflow.execute("请分析这份合同文档");
        result.put("document_test", Map.of(
            "query", "请分析这份合同文档",
            "output", docResult.getString("output"),
            "success", true
        ));

        return ResponseEntity.ok(result);
    }
}
