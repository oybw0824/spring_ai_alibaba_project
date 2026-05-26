package com.alibaba.ai.workflow;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.KeyStrategy;
import com.alibaba.cloud.ai.graph.KeyStrategyFactory;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.action.AsyncEdgeAction;
import com.alibaba.cloud.ai.graph.action.AsyncNodeAction;
import com.alibaba.cloud.ai.graph.state.OverAllState;
import com.alibaba.cloud.ai.graph.state.strategy.AppendStrategy;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;

/**
 * 通用工作流引擎
 * 
 * 提供通用的工作流封装，支持动态配置节点和边，屏蔽底层 Graph API 细节。
 * 
 * 使用示例：
 * 
 * ```java
 * // 创建工作流构建器
 * WorkflowBuilder builder = new WorkflowBuilder(chatClientBuilder);
 * 
 * // 添加节点
 * builder.addAgentNode("classifier", "分类器", classifierPrompt);
 * builder.addAgentNode("data_analysis", "数据分析", dataPrompt);
 * builder.addToolNode("calculator", "计算器", new CalculatorTool());
 * 
 * // 添加边
 * builder.addEdge(WorkflowBuilder.START, "classifier");
 * builder.addConditionalEdges("classifier", dispatcher, mapping);
 * 
 * // 构建并执行
 * GenericWorkflow workflow = builder.build();
 * WorkflowResult result = workflow.execute("用户查询");
 * ```
 */
@Slf4j
@Component
public class GenericWorkflow {

    private final CompiledGraph compiledGraph;
    private final Set<String> nodeIds;

    /**
     * 私有构造函数，通过 Builder 创建
     */
    private GenericWorkflow(CompiledGraph compiledGraph, Set<String> nodeIds) {
        this.compiledGraph = compiledGraph;
        this.nodeIds = nodeIds;
    }

    /**
     * 执行工作流
     * @param input 输入数据
     * @return 执行结果
     */
    public WorkflowResult execute(String input) {
        log.info("执行工作流，输入: {}", input);
        OverAllState state = new OverAllState();
        state.setValue("input", input);
        OverAllState resultState = compiledGraph.execute(state);
        return WorkflowResult.fromState(resultState);
    }

    /**
     * 执行工作流（带初始状态）
     */
    public WorkflowResult execute(Map<String, Object> initialState) {
        log.info("执行工作流，初始状态: {}", initialState);
        OverAllState state = new OverAllState();
        initialState.forEach(state::setValue);
        OverAllState resultState = compiledGraph.execute(state);
        return WorkflowResult.fromState(resultState);
    }

    /**
     * 获取工作流节点列表
     */
    public Set<String> getNodeIds() {
        return nodeIds;
    }

    // ==================== 工作流构建器 ====================

    /**
     * 工作流构建器 - 提供流畅的 API 来构建工作流
     */
    public static class WorkflowBuilder {

        public static final String START = StateGraph.START;
        public static final String END = StateGraph.END;

        private final ChatClient.Builder chatClientBuilder;
        private final Map<String, KeyStrategy> keyStrategies = new HashMap<>();
        private final Map<String, AsyncNodeAction> nodes = new LinkedHashMap<>();
        private final List<EdgeDefinition> edges = new ArrayList<>();
        private String startNode;

        public WorkflowBuilder(ChatClient.Builder chatClientBuilder) {
            this.chatClientBuilder = chatClientBuilder;
            // 默认状态键
            keyStrategies.put("input", new ReplaceStrategy());
            keyStrategies.put("output", new ReplaceStrategy());
            keyStrategies.put("messages", new AppendStrategy());
        }

        /**
         * 添加状态键策略
         */
        public WorkflowBuilder addKeyStrategy(String key, KeyStrategy strategy) {
            keyStrategies.put(key, strategy);
            return this;
        }

        /**
         * 添加替换策略的状态键
         */
        public WorkflowBuilder addReplaceKey(String key) {
            keyStrategies.put(key, new ReplaceStrategy());
            return this;
        }

        /**
         * 添加追加策略的状态键
         */
        public WorkflowBuilder addAppendKey(String key) {
            keyStrategies.put(key, new AppendStrategy());
            return this;
        }

        /**
         * 添加 Agent 节点
         */
        public WorkflowBuilder addAgentNode(String id, String name, String systemPrompt) {
            AsyncNodeAction node = createAgentNode(systemPrompt);
            nodes.put(id, node);
            log.debug("添加 Agent 节点: {}", id);
            return this;
        }

        /**
         * 添加自定义节点
         */
        public WorkflowBuilder addNode(String id, AsyncNodeAction action) {
            nodes.put(id, AsyncNodeAction.node_async(action));
            log.debug("添加自定义节点: {}", id);
            return this;
        }

        /**
         * 添加工具节点
         */
        public WorkflowBuilder addToolNode(String id, Object tool) {
            AsyncNodeAction node = createToolNode(tool);
            nodes.put(id, node);
            log.debug("添加工具节点: {}", id);
            return this;
        }

        /**
         * 添加固定边
         */
        public WorkflowBuilder addEdge(String from, String to) {
            edges.add(new EdgeDefinition(from, to, null, null));
            if (from.equals(START)) {
                this.startNode = to;
            }
            log.debug("添加边: {} -> {}", from, to);
            return this;
        }

        /**
         * 添加条件边
         */
        public WorkflowBuilder addConditionalEdges(String from, 
                Function<OverAllState, String> dispatcher, 
                Map<String, String> mapping) {
            edges.add(new EdgeDefinition(from, null, dispatcher, mapping));
            log.debug("添加条件边: {}", from);
            return this;
        }

        /**
         * 设置开始节点
         */
        public WorkflowBuilder startWith(String nodeId) {
            this.startNode = nodeId;
            edges.add(new EdgeDefinition(START, nodeId, null, null));
            return this;
        }

        /**
         * 构建工作流
         */
        public GenericWorkflow build() {
            log.info("构建工作流，节点数: {}, 边数: {}", nodes.size(), edges.size());
            
            // 验证
            if (startNode == null) {
                throw new IllegalStateException("必须设置开始节点");
            }
            if (!nodes.containsKey(startNode)) {
                throw new IllegalStateException("开始节点不存在: " + startNode);
            }

            // 创建状态图
            StateGraph stateGraph = new StateGraph(createKeyStrategyFactory());

            // 添加节点
            nodes.forEach(stateGraph::addNode);

            // 添加边
            for (EdgeDefinition edge : edges) {
                if (edge.isConditional()) {
                    stateGraph.addConditionalEdges(
                        edge.from,
                        AsyncEdgeAction.edge_async(edge.dispatcher),
                        edge.mapping
                    );
                } else {
                    stateGraph.addEdge(edge.from, edge.to);
                }
            }

            // 编译并返回
            CompiledGraph compiled = stateGraph.compile();
            return new GenericWorkflow(compiled, nodes.keySet());
        }

        /**
         * 创建 Agent 节点
         */
        private AsyncNodeAction createAgentNode(String systemPrompt) {
            return AsyncNodeAction.node_async(state -> {
                String input = (String) state.getValue("input");
                ChatClient chatClient = chatClientBuilder.build();
                
                String response = chatClient.prompt()
                        .system(systemPrompt)
                        .user(input)
                        .call()
                        .content();

                Map<String, Object> updates = new HashMap<>();
                updates.put("output", response);
                return updates;
            });
        }

        /**
         * 创建工具节点
         */
        private AsyncNodeAction createToolNode(Object tool) {
            return AsyncNodeAction.node_async(state -> {
                Map<String, Object> updates = new HashMap<>();
                try {
                    // 反射调用工具方法
                    java.lang.reflect.Method method = tool.getClass().getMethod("execute", Map.class);
                    Object result = method.invoke(tool, state.getValues());
                    updates.put("output", result);
                } catch (Exception e) {
                    updates.put("output", "工具执行失败: " + e.getMessage());
                }
                return updates;
            });
        }

        /**
         * 创建状态策略工厂
         */
        private KeyStrategyFactory createKeyStrategyFactory() {
            return () -> new HashMap<>(keyStrategies);
        }

        /**
         * 边定义
         */
        private static class EdgeDefinition {
            String from;
            String to;
            Function<OverAllState, String> dispatcher;
            Map<String, String> mapping;

            EdgeDefinition(String from, String to, 
                    Function<OverAllState, String> dispatcher, 
                    Map<String, String> mapping) {
                this.from = from;
                this.to = to;
                this.dispatcher = dispatcher;
                this.mapping = mapping;
            }

            boolean isConditional() {
                return dispatcher != null && mapping != null;
            }
        }
    }

    // ==================== 工作流模板 ====================

    /**
     * 工作流模板工厂 - 提供预设的工作流模式
     */
    @Component
    public static class WorkflowTemplateFactory {

        private final ChatClient.Builder chatClientBuilder;

        @Autowired
        public WorkflowTemplateFactory(ChatClient.Builder chatClientBuilder) {
            this.chatClientBuilder = chatClientBuilder;
        }

        /**
         * 创建条件分支工作流模板
         * 根据第一个 Agent 的结果判断执行哪个分支
         */
        public GenericWorkflow createConditionalWorkflow() {
            return new WorkflowBuilder(chatClientBuilder)
                    .addReplaceKey("task_type")
                    .addReplaceKey("classifier_response")
                    .addReplaceKey("analysis_result")
                    .addReplaceKey("document_result")
                    .addReplaceKey("calculator_result")
                    
                    // 添加节点
                    .addAgentNode("classifier", "分类器", """
                            你是一个智能任务分类器。请分析用户的请求，并返回任务类型。
                            任务类型：data_analysis 或 document_processing。
                            请只返回任务类型名称。
                            """)
                    .addAgentNode("data_analysis", "数据分析专家", """
                            你是一个数据分析专家。请分析用户的数据相关请求，提供专业的分析建议。
                            """)
                    .addAgentNode("document", "文档处理专家", """
                            你是一个文档处理专家。请分析用户的文档处理请求，提供专业的处理方案。
                            """)
                    .addToolNode("calculator", new CalculatorTool())
                    
                    // 添加边
                    .startWith("classifier")
                    .addConditionalEdges("classifier", 
                        state -> {
                            String response = (String) state.getValue("classifier_response");
                            String taskType = response.trim().toLowerCase();
                            if (taskType.contains("data") || taskType.contains("analysis")) {
                                state.setValue("task_type", "data_analysis");
                                return "data_analysis";
                            } else if (taskType.contains("document") || taskType.contains("text")) {
                                state.setValue("task_type", "document");
                                return "document";
                            }
                            return END;
                        },
                        Map.of("data_analysis", "data_analysis", "document", "document", END, END))
                    .addEdge("data_analysis", "calculator")
                    .addEdge("document", "calculator")
                    .addEdge("calculator", END)
                    
                    .build();
        }

        /**
         * 创建顺序工作流模板
         */
        public GenericWorkflow createSequentialWorkflow(List<String> agentPrompts) {
            WorkflowBuilder builder = new WorkflowBuilder(chatClientBuilder);
            
            String prevNode = START;
            for (int i = 0; i < agentPrompts.size(); i++) {
                String nodeId = "agent_" + i;
                builder.addAgentNode(nodeId, "Agent " + i, agentPrompts.get(i));
                builder.addEdge(prevNode, nodeId);
                prevNode = nodeId;
            }
            builder.addEdge(prevNode, END);
            
            return builder.build();
        }

        /**
         * 创建循环工作流模板
         */
        public GenericWorkflow createLoopWorkflow(String agentPrompt, 
                Function<OverAllState, Boolean> continueCondition) {
            return new WorkflowBuilder(chatClientBuilder)
                    .addAgentNode("loop_agent", "循环代理", agentPrompt)
                    .startWith("loop_agent")
                    .addConditionalEdges("loop_agent",
                        state -> continueCondition.apply(state) ? "loop_agent" : END,
                        Map.of("loop_agent", "loop_agent", END, END))
                    .build();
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

    // ==================== 结果封装 ====================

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
}
