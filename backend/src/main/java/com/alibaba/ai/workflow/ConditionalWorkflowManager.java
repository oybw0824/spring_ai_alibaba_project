package com.alibaba.ai.workflow;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.KeyStrategy;
import com.alibaba.cloud.ai.graph.KeyStrategyFactory;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.action.AsyncEdgeAction;
import com.alibaba.cloud.ai.graph.action.AsyncNodeAction;
import com.alibaba.cloud.ai.graph.state.OverAllState;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * 条件工作流管理器
 * 
 * 高级封装，屏蔽 Spring AI Alibaba Graph 的底层实现细节，
 * 提供简洁的 API 来构建和执行条件分支工作流。
 * 
 * 使用示例：
 * 
 * ```java
 * ConditionalWorkflowManager workflow = new ConditionalWorkflowManager(chatClientBuilder);
 * OverAllState result = workflow.execute("计算 25 * 4 + 18");
 * ```
 */
@Slf4j
@Component
public class ConditionalWorkflowManager {

    private final ConditionalWorkflowExecutor executor;

    @Autowired
    public ConditionalWorkflowManager(ChatClient.Builder chatClientBuilder) {
        this.executor = ConditionalWorkflowExecutor.create(chatClientBuilder);
        log.info("条件工作流管理器初始化完成");
    }

    /**
     * 执行工作流
     * @param userQuery 用户查询
     * @return 工作流执行结果
     */
    public WorkflowResult execute(String userQuery) {
        log.info("执行条件工作流，输入: {}", userQuery);
        OverAllState state = executor.execute(userQuery);
        return WorkflowResult.fromState(state);
    }

    /**
     * 执行工作流（异步）
     */
    public WorkflowResult executeAsync(String userQuery) {
        log.info("异步执行条件工作流，输入: {}", userQuery);
        OverAllState state = executor.executeAsync(userQuery);
        return WorkflowResult.fromState(state);
    }

    /**
     * 获取工作流状态信息
     */
    public WorkflowInfo getWorkflowInfo() {
        return new WorkflowInfo(
            "conditional-workflow",
            "根据分类结果执行不同的 Agent",
            new String[]{"classifier", "data_analysis", "document", "calculator"},
            new String[]{"START -> classifier", "classifier -> [data_analysis|document]", 
                        "data_analysis -> calculator", "document -> calculator", "calculator -> END"}
        );
    }

    // ==================== 内部执行器（封装工作流组装） ====================

    /**
     * 工作流执行器 - 封装 StateGraph 的构建和执行
     */
    private static class ConditionalWorkflowExecutor {
        
        private final CompiledGraph compiledGraph;

        private ConditionalWorkflowExecutor(CompiledGraph compiledGraph) {
            this.compiledGraph = compiledGraph;
        }

        /**
         * 创建工作流执行器
         */
        public static ConditionalWorkflowExecutor create(ChatClient.Builder chatClientBuilder) {
            CompiledGraph graph = buildCompiledGraph(chatClientBuilder);
            return new ConditionalWorkflowExecutor(graph);
        }

        /**
         * 构建编译后的图
         */
        private static CompiledGraph buildCompiledGraph(ChatClient.Builder chatClientBuilder) {
            // 1. 定义状态策略
            KeyStrategyFactory keyStrategyFactory = createKeyStrategyFactory();

            // 2. 创建状态图
            StateGraph stateGraph = new StateGraph(keyStrategyFactory);

            // 3. 添加节点（使用工厂方法创建）
            stateGraph.addNode("classifier", createClassifierNode(chatClientBuilder))
                     .addNode("data_analysis", createDataAnalysisNode(chatClientBuilder))
                     .addNode("document", createDocumentNode(chatClientBuilder))
                     .addNode("calculator", createCalculatorNode());

            // 4. 添加边（使用工厂方法创建）
            stateGraph.addEdge(StateGraph.START, "classifier")
                     .addConditionalEdges("classifier", createTaskDispatcher(), createEdgeMapping())
                     .addEdge("data_analysis", "calculator")
                     .addEdge("document", "calculator")
                     .addEdge("calculator", StateGraph.END);

            // 5. 编译图
            return stateGraph.compile();
        }

        /**
         * 创建状态策略工厂
         */
        private static KeyStrategyFactory createKeyStrategyFactory() {
            return () -> {
                Map<String, KeyStrategy> keyStrategyMap = new HashMap<>();
                keyStrategyMap.put("query", new ReplaceStrategy());
                keyStrategyMap.put("task_type", new ReplaceStrategy());
                keyStrategyMap.put("classifier_response", new ReplaceStrategy());
                keyStrategyMap.put("analysis_result", new ReplaceStrategy());
                keyStrategyMap.put("document_result", new ReplaceStrategy());
                keyStrategyMap.put("calculator_result", new ReplaceStrategy());
                return keyStrategyMap;
            };
        }

        /**
         * 创建分类器节点
         */
        private static AsyncNodeAction createClassifierNode(ChatClient.Builder chatClientBuilder) {
            return AsyncNodeAction.node_async(state -> {
                String query = (String) state.getValue("query");
                ChatClient chatClient = chatClientBuilder.build();
                
                String response = chatClient.prompt()
                        .system("""
                                你是一个智能任务分类器。请分析用户的请求，并返回任务类型。
                                
                                任务类型：
                                - data_analysis: 涉及数据分析、数学计算、统计分析的任务
                                - document_processing: 涉及文档处理、文本分析、文件操作的任务
                                
                                请只返回任务类型名称。
                                """)
                        .user(query)
                        .call()
                        .content();

                Map<String, Object> updates = new HashMap<>();
                updates.put("classifier_response", response);
                
                String taskType = response.trim().toLowerCase();
                if (taskType.contains("data") || taskType.contains("analysis") || taskType.contains("calcul")) {
                    updates.put("task_type", "data_analysis");
                } else if (taskType.contains("document") || taskType.contains("text") || taskType.contains("file")) {
                    updates.put("task_type", "document");
                } else {
                    updates.put("task_type", StateGraph.END);
                }
                return updates;
            });
        }

        /**
         * 创建数据分析节点
         */
        private static AsyncNodeAction createDataAnalysisNode(ChatClient.Builder chatClientBuilder) {
            return AsyncNodeAction.node_async(state -> {
                String query = (String) state.getValue("query");
                ChatClient chatClient = chatClientBuilder.build();
                
                String response = chatClient.prompt()
                        .system("你是一个数据分析专家。请分析用户的数据相关请求，提供专业的分析和计算建议。")
                        .user(query)
                        .call()
                        .content();

                Map<String, Object> updates = new HashMap<>();
                updates.put("analysis_result", response);
                return updates;
            });
        }

        /**
         * 创建文档处理节点
         */
        private static AsyncNodeAction createDocumentNode(ChatClient.Builder chatClientBuilder) {
            return AsyncNodeAction.node_async(state -> {
                String query = (String) state.getValue("query");
                ChatClient chatClient = chatClientBuilder.build();
                
                String response = chatClient.prompt()
                        .system("你是一个文档处理专家。请分析用户的文档处理请求，提供专业的处理方案。")
                        .user(query)
                        .call()
                        .content();

                Map<String, Object> updates = new HashMap<>();
                updates.put("document_result", response);
                return updates;
            });
        }

        /**
         * 创建计算器节点
         */
        private static AsyncNodeAction createCalculatorNode() {
            return AsyncNodeAction.node_async(state -> {
                String query = (String) state.getValue("query");
                String expression = extractExpression(query);
                String result;
                
                if (expression != null && !expression.isEmpty()) {
                    try {
                        double value = evaluateExpression(expression);
                        result = String.format("计算结果: %.2f", value);
                    } catch (Exception e) {
                        result = "计算错误: " + e.getMessage();
                    }
                } else {
                    result = "未找到可计算的数学表达式";
                }

                Map<String, Object> updates = new HashMap<>();
                updates.put("calculator_result", result);
                return updates;
            });
        }

        /**
         * 创建任务分发器
         */
        private static AsyncEdgeAction createTaskDispatcher() {
            return AsyncEdgeAction.edge_async(state -> {
                String taskType = (String) state.getValue("task_type");
                if ("data_analysis".equals(taskType)) {
                    return "data_analysis";
                } else if ("document".equals(taskType)) {
                    return "document";
                } else {
                    return StateGraph.END;
                }
            });
        }

        /**
         * 创建边映射
         */
        private static Map<String, String> createEdgeMapping() {
            Map<String, String> mapping = new HashMap<>();
            mapping.put("data_analysis", "data_analysis");
            mapping.put("document", "document");
            mapping.put(StateGraph.END, StateGraph.END);
            return mapping;
        }

        /**
         * 提取数学表达式
         */
        private static String extractExpression(String query) {
            return query.replaceAll("[^0-9+\\-*/().]", "");
        }

        /**
         * 计算表达式
         */
        private static double evaluateExpression(String expression) throws Exception {
            return (double) new javax.script.ScriptEngineManager()
                    .getEngineByName("JavaScript")
                    .eval(expression.replace(" ", ""));
        }

        /**
         * 执行工作流
         */
        public OverAllState execute(String userQuery) {
            OverAllState initialState = new OverAllState();
            initialState.setValue("query", userQuery);
            return compiledGraph.execute(initialState);
        }

        /**
         * 异步执行工作流
         */
        public OverAllState executeAsync(String userQuery) {
            OverAllState initialState = new OverAllState();
            initialState.setValue("query", userQuery);
            return compiledGraph.execute(initialState);
        }
    }

    // ==================== 结果封装类 ====================

    /**
     * 工作流执行结果
     */
    public static class WorkflowResult {
        private String userQuery;
        private String taskType;
        private String classifierResponse;
        private String analysisResult;
        private String documentResult;
        private String calculatorResult;
        private boolean success;

        // Factory method
        public static WorkflowResult fromState(OverAllState state) {
            WorkflowResult result = new WorkflowResult();
            result.userQuery = (String) state.getValue("query");
            result.taskType = (String) state.getValue("task_type");
            result.classifierResponse = (String) state.getValue("classifier_response");
            result.analysisResult = (String) state.getValue("analysis_result");
            result.documentResult = (String) state.getValue("document_result");
            result.calculatorResult = (String) state.getValue("calculator_result");
            result.success = state.getValue("task_type") != null;
            return result;
        }

        // Getters
        public String getUserQuery() { return userQuery; }
        public String getTaskType() { return taskType; }
        public String getClassifierResponse() { return classifierResponse; }
        public String getAnalysisResult() { return analysisResult; }
        public String getDocumentResult() { return documentResult; }
        public String getCalculatorResult() { return calculatorResult; }
        public boolean isSuccess() { return success; }

        @Override
        public String toString() {
            return String.format(
                "WorkflowResult{query='%s', taskType='%s', success=%s}",
                userQuery, taskType, success
            );
        }
    }

    // ==================== 工作流信息类 ====================

    /**
     * 工作流信息
     */
    public record WorkflowInfo(
        String id,
        String description,
        String[] nodes,
        String[] edges
    ) {}
}
