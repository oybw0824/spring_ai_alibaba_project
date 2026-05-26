package com.alibaba.ai.workflow.factory;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.KeyStrategy;
import com.alibaba.cloud.ai.graph.KeyStrategyFactory;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.action.AsyncEdgeAction;
import com.alibaba.cloud.ai.graph.action.AsyncNodeAction;
import com.alibaba.cloud.ai.graph.state.OverAllState;
import com.alibaba.cloud.ai.graph.state.strategy.AppendStrategy;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;

import java.util.*;
import java.util.function.Function;

/**
 * 工作流工厂类
 * 
 * 提供工厂化方式创建工作流，完全屏蔽 Spring AI Alibaba Graph 的底层实现细节。
 * 
 * 使用示例：
 * 
 * // 方式1：使用预设模板
 * Workflow workflow = WorkflowFactory.createConditionalWorkflow(chatClientBuilder);
 * WorkflowResult result = workflow.execute("计算 25 * 4");
 * 
 * // 方式2：使用配置创建
 * WorkflowConfig config = WorkflowConfig.builder()
 *     .addNode(NodeConfig.agent("classifier", "分类器提示词"))
 *     .addNode(NodeConfig.agent("data_analysis", "数据分析提示词"))
 *     .addNode(NodeConfig.tool("calculator", new CalculatorTool()))
 *     .addEdge("classifier", "data_analysis")
 *     .addEdge("data_analysis", "calculator")
 *     .startNode("classifier")
 *     .build();
 * Workflow workflow = WorkflowFactory.create(config, chatClientBuilder);
 */
@Slf4j
public final class WorkflowFactory {

    private WorkflowFactory() {
        // 私有构造函数，防止实例化
    }

    // ==================== 预设模板方法 ====================

    /**
     * 创建条件分支工作流
     * 根据第一个 Agent 的分类结果判断执行哪个分支
     */
    public static Workflow createConditionalWorkflow(ChatClient.Builder chatClientBuilder) {
        log.info("创建条件分支工作流");
        
        WorkflowConfig config = WorkflowConfig.builder()
            // 添加状态键
            .addStateKey("task_type", StateKeyStrategy.REPLACE)
            .addStateKey("classifier_response", StateKeyStrategy.REPLACE)
            .addStateKey("analysis_result", StateKeyStrategy.REPLACE)
            .addStateKey("document_result", StateKeyStrategy.REPLACE)
            .addStateKey("calculator_result", StateKeyStrategy.REPLACE)
            
            // 添加节点
            .addNode(NodeConfig.agent("classifier", """
                    你是一个智能任务分类器。请分析用户的请求，并返回任务类型。
                    任务类型：data_analysis 或 document_processing。
                    请只返回任务类型名称，不要添加其他内容。
                    """))
            .addNode(NodeConfig.agent("data_analysis", """
                    你是一个数据分析专家。请分析用户的数据相关请求，提供专业的分析和计算建议。
                    """))
            .addNode(NodeConfig.agent("document", """
                    你是一个文档处理专家。请分析用户的文档处理请求，提供专业的处理方案。
                    """))
            .addNode(NodeConfig.tool("calculator", new CalculatorTool()))
            
            // 添加固定边
            .addEdge("data_analysis", "calculator")
            .addEdge("document", "calculator")
            .addEdge("calculator", WorkflowConfig.END)
            
            // 添加条件边（分类器 -> 分支）
            .addConditionalEdge(ConditionalEdgeConfig.builder()
                .from("classifier")
                .dispatcher(state -> {
                    String response = (String) state.getValue("classifier_response");
                    String taskType = response.trim().toLowerCase();
                    if (taskType.contains("data") || taskType.contains("analysis") || taskType.contains("calcul")) {
                        state.setValue("task_type", "data_analysis");
                        return "data_analysis";
                    } else if (taskType.contains("document") || taskType.contains("text") || taskType.contains("file")) {
                        state.setValue("task_type", "document");
                        return "document";
                    }
                    return WorkflowConfig.END;
                })
                .addMapping("data_analysis", "data_analysis")
                .addMapping("document", "document")
                .addMapping(WorkflowConfig.END, WorkflowConfig.END)
                .build())
            
            // 设置开始节点
            .startNode("classifier")
            .build();
        
        return create(config, chatClientBuilder);
    }

    /**
     * 创建顺序工作流
     * 按顺序执行多个 Agent
     */
    public static Workflow createSequentialWorkflow(List<String> prompts, ChatClient.Builder chatClientBuilder) {
        log.info("创建顺序工作流，Agent数量: {}", prompts.size());
        
        WorkflowConfig.WorkflowConfigBuilder configBuilder = WorkflowConfig.builder();
        
        String prevNode = WorkflowConfig.START;
        for (int i = 0; i < prompts.size(); i++) {
            String nodeId = "agent_" + i;
            configBuilder.addNode(NodeConfig.agent(nodeId, prompts.get(i)));
            configBuilder.addEdge(prevNode, nodeId);
            prevNode = nodeId;
        }
        configBuilder.addEdge(prevNode, WorkflowConfig.END);
        
        return create(configBuilder.build(), chatClientBuilder);
    }

    /**
     * 创建循环工作流
     * 循环执行直到满足条件
     */
    public static Workflow createLoopWorkflow(String prompt, 
            Function<OverAllState, Boolean> continueCondition, 
            ChatClient.Builder chatClientBuilder) {
        log.info("创建循环工作流");
        
        WorkflowConfig config = WorkflowConfig.builder()
            .addNode(NodeConfig.agent("loop_agent", prompt))
            .addConditionalEdge(ConditionalEdgeConfig.builder()
                .from("loop_agent")
                .dispatcher(state -> continueCondition.apply(state) ? "loop_agent" : WorkflowConfig.END)
                .addMapping("loop_agent", "loop_agent")
                .addMapping(WorkflowConfig.END, WorkflowConfig.END)
                .build())
            .startNode("loop_agent")
            .build();
        
        return create(config, chatClientBuilder);
    }

    /**
     * 创建简单问答工作流
     */
    public static Workflow createSimpleWorkflow(String systemPrompt, ChatClient.Builder chatClientBuilder) {
        log.info("创建简单问答工作流");
        
        WorkflowConfig config = WorkflowConfig.builder()
            .addNode(NodeConfig.agent("qa_agent", systemPrompt))
            .addEdge("qa_agent", WorkflowConfig.END)
            .startNode("qa_agent")
            .build();
        
        return create(config, chatClientBuilder);
    }

    // ==================== 通用创建方法 ====================

    /**
     * 根据配置创建工作流
     * @param config 工作流配置
     * @param chatClientBuilder ChatClient 构建器
     * @return 工作流实例
     */
    public static Workflow create(WorkflowConfig config, ChatClient.Builder chatClientBuilder) {
        log.info("根据配置创建工作流，节点数: {}, 边数: {}", 
                config.getNodes().size(), 
                config.getEdges().size() + 
                (config.getConditionalEdges() != null ? config.getConditionalEdges().size() : 0));
        
        // 验证配置
        validateConfig(config);
        
        // 创建状态图
        StateGraph stateGraph = new StateGraph(createKeyStrategyFactory(config.getStateKeys()));
        
        // 添加节点
        for (NodeConfig node : config.getNodes()) {
            AsyncNodeAction action = createNodeAction(node, chatClientBuilder);
            stateGraph.addNode(node.getId(), action);
        }
        
        // 添加固定边
        for (EdgeConfig edge : config.getEdges()) {
            stateGraph.addEdge(edge.getFrom(), edge.getTo());
        }
        
        // 添加条件边
        if (config.getConditionalEdges() != null) {
            for (ConditionalEdgeConfig edge : config.getConditionalEdges()) {
                stateGraph.addConditionalEdges(
                    edge.getFrom(),
                    AsyncEdgeAction.edge_async(edge.getDispatcher()),
                    edge.getMapping()
                );
            }
        }
        
        // 编译并返回工作流
        CompiledGraph compiledGraph = stateGraph.compile();
        return new Workflow(compiledGraph, config);
    }

    // ==================== 辅助方法 ====================

    /**
     * 验证配置
     */
    private static void validateConfig(WorkflowConfig config) {
        if (config.getStartNode() == null || config.getStartNode().isEmpty()) {
            throw new IllegalArgumentException("必须设置开始节点");
        }
        
        boolean startNodeExists = config.getNodes().stream()
            .anyMatch(node -> node.getId().equals(config.getStartNode()));
        if (!startNodeExists) {
            throw new IllegalArgumentException("开始节点不存在: " + config.getStartNode());
        }
    }

    /**
     * 创建状态策略工厂
     */
    private static KeyStrategyFactory createKeyStrategyFactory(Map<String, StateKeyStrategy> stateKeys) {
        return () -> {
            Map<String, KeyStrategy> strategies = new HashMap<>();
            
            // 默认状态键
            strategies.put("input", new ReplaceStrategy());
            strategies.put("output", new ReplaceStrategy());
            strategies.put("messages", new AppendStrategy());
            
            // 用户配置的状态键
            if (stateKeys != null) {
                stateKeys.forEach((key, strategy) -> {
                    strategies.put(key, strategy == StateKeyStrategy.REPLACE 
                        ? new ReplaceStrategy() : new AppendStrategy());
                });
            }
            
            return strategies;
        };
    }

    /**
     * 创建节点动作
     */
    private static AsyncNodeAction createNodeAction(NodeConfig node, ChatClient.Builder chatClientBuilder) {
        return switch (node.getType()) {
            case AGENT -> createAgentNodeAction(node.getPrompt(), chatClientBuilder);
            case TOOL -> createToolNodeAction(node.getTool());
            case CUSTOM -> AsyncNodeAction.node_async(node.getAction());
        };
    }

    /**
     * 创建 Agent 节点动作
     */
    private static AsyncNodeAction createAgentNodeAction(String prompt, ChatClient.Builder chatClientBuilder) {
        return AsyncNodeAction.node_async(state -> {
            String input = (String) state.getValue("input");
            ChatClient chatClient = chatClientBuilder.build();
            
            String response = chatClient.prompt()
                    .system(prompt)
                    .user(input)
                    .call()
                    .content();

            Map<String, Object> updates = new HashMap<>();
            updates.put("output", response);
            // 如果是分类器节点，保存分类响应
            if (state.containsKey("classifier_response")) {
                updates.put("classifier_response", response);
            }
            // 如果是数据分析节点，保存分析结果
            if (state.containsKey("analysis_result")) {
                updates.put("analysis_result", response);
            }
            // 如果是文档节点，保存文档结果
            if (state.containsKey("document_result")) {
                updates.put("document_result", response);
            }
            return updates;
        });
    }

    /**
     * 创建工具节点动作
     */
    private static AsyncNodeAction createToolNodeAction(Object tool) {
        return AsyncNodeAction.node_async(state -> {
            Map<String, Object> updates = new HashMap<>();
            try {
                java.lang.reflect.Method method = tool.getClass().getMethod("execute", Map.class);
                Object result = method.invoke(tool, state.getValues());
                updates.put("output", result);
                updates.put("calculator_result", result);
            } catch (Exception e) {
                updates.put("output", "工具执行失败: " + e.getMessage());
            }
            return updates;
        });
    }

    // ==================== 配置类 ====================

    /**
     * 工作流配置
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WorkflowConfig {
        public static final String START = StateGraph.START;
        public static final String END = StateGraph.END;

        @Builder.Default
        private List<NodeConfig> nodes = new ArrayList<>();
        
        @Builder.Default
        private List<EdgeConfig> edges = new ArrayList<>();
        
        private List<ConditionalEdgeConfig> conditionalEdges;
        
        @Builder.Default
        private Map<String, StateKeyStrategy> stateKeys = new HashMap<>();
        
        private String startNode;

        public WorkflowConfig addNode(NodeConfig node) {
            this.nodes.add(node);
            return this;
        }

        public WorkflowConfig addEdge(String from, String to) {
            this.edges.add(EdgeConfig.of(from, to));
            return this;
        }

        public WorkflowConfig addConditionalEdge(ConditionalEdgeConfig edge) {
            if (this.conditionalEdges == null) {
                this.conditionalEdges = new ArrayList<>();
            }
            this.conditionalEdges.add(edge);
            return this;
        }

        public WorkflowConfig addStateKey(String key, StateKeyStrategy strategy) {
            this.stateKeys.put(key, strategy);
            return this;
        }
    }

    /**
     * 节点配置
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NodeConfig {
        private String id;
        private NodeType type;
        private String prompt;
        private Object tool;
        private Function<OverAllState, Map<String, Object>> action;

        public static NodeConfig agent(String id, String prompt) {
            return NodeConfig.builder()
                .id(id)
                .type(NodeType.AGENT)
                .prompt(prompt)
                .build();
        }

        public static NodeConfig tool(String id, Object tool) {
            return NodeConfig.builder()
                .id(id)
                .type(NodeType.TOOL)
                .tool(tool)
                .build();
        }

        public static NodeConfig custom(String id, Function<OverAllState, Map<String, Object>> action) {
            return NodeConfig.builder()
                .id(id)
                .type(NodeType.CUSTOM)
                .action(action)
                .build();
        }

        public enum NodeType {
            AGENT, TOOL, CUSTOM
        }
    }

    /**
     * 边配置
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EdgeConfig {
        private String from;
        private String to;

        public static EdgeConfig of(String from, String to) {
            return EdgeConfig.builder()
                .from(from)
                .to(to)
                .build();
        }
    }

    /**
     * 条件边配置
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConditionalEdgeConfig {
        private String from;
        private Function<OverAllState, String> dispatcher;
        
        @Builder.Default
        private Map<String, String> mapping = new HashMap<>();

        public ConditionalEdgeConfig addMapping(String condition, String targetNode) {
            this.mapping.put(condition, targetNode);
            return this;
        }
    }

    /**
     * 状态键策略
     */
    public enum StateKeyStrategy {
        REPLACE, APPEND
    }

    // ==================== 工作流实例类 ====================

    /**
     * 工作流实例
     */
    public static class Workflow {
        private final CompiledGraph compiledGraph;
        private final WorkflowConfig config;

        public Workflow(CompiledGraph compiledGraph, WorkflowConfig config) {
            this.compiledGraph = compiledGraph;
            this.config = config;
        }

        /**
         * 执行工作流
         */
        public WorkflowResult execute(String input) {
            log.debug("执行工作流，输入: {}", input);
            OverAllState state = new OverAllState();
            state.setValue("input", input);
            OverAllState resultState = compiledGraph.execute(state);
            return WorkflowResult.fromState(resultState);
        }

        /**
         * 执行工作流（带初始状态）
         */
        public WorkflowResult execute(Map<String, Object> initialState) {
            log.debug("执行工作流，初始状态: {}", initialState);
            OverAllState state = new OverAllState();
            initialState.forEach(state::setValue);
            OverAllState resultState = compiledGraph.execute(state);
            return WorkflowResult.fromState(resultState);
        }

        /**
         * 获取配置
         */
        public WorkflowConfig getConfig() {
            return config;
        }
    }

    /**
     * 工作流执行结果
     */
    public static class WorkflowResult {
        private Map<String, Object> values = new HashMap<>();

        public static WorkflowResult fromState(OverAllState state) {
            WorkflowResult result = new WorkflowResult();
            result.values = state.getValues();
            return result;
        }

        public String getString(String key) {
            return (String) values.get(key);
        }

        public Integer getInteger(String key) {
            return (Integer) values.get(key);
        }

        public Boolean getBoolean(String key) {
            return (Boolean) values.get(key);
        }

        public Object get(String key) {
            return values.get(key);
        }

        public Map<String, Object> getAll() {
            return values;
        }

        public boolean containsKey(String key) {
            return values.containsKey(key);
        }

        @Override
        public String toString() {
            return "WorkflowResult{" + values + "}";
        }
    }

    // ==================== 工具示例 ====================

    /**
     * 计算器工具
     */
    public static class CalculatorTool {
        public String execute(Map<String, Object> state) {
            String input = (String) state.get("input");
            String expression = input.replaceAll("[^0-9+\\-*/().]", "");
            
            if (expression.isEmpty()) {
                return "未找到可计算的表达式";
            }
            
            try {
                double result = (double) new javax.script.ScriptEngineManager()
                        .getEngineByName("JavaScript")
                        .eval(expression);
                return String.format("计算结果: %.2f", result);
            } catch (Exception e) {
                return "计算错误: " + e.getMessage();
            }
        }
    }
}
