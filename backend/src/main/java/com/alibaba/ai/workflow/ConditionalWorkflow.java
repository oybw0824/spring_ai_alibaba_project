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

/**
 * Spring AI Alibaba Graph 条件工作流实现
 * 
 * 工作流结构：
 * ┌─────────────────────────────────────────────────────────────┐
 * │                    START                                   │
 * └──────────────────────────┬────────────────────────────────┘
 *                           ▼
 * ┌─────────────────────────────────────────────────────────────┐
 * │  ClassifierNode (分类器节点)                               │
 * │  - 分析用户输入，判断任务类型                               │
 * │  - 设置 state: task_type = "data_analysis" or             │
 * │                 "document_processing"                      │
 * └──────────────────────────┬────────────────────────────────┘
 *                           ▼
 *              ┌────────────┴────────────┐
 *              │ 条件分支判断             │
 *              │ task_type == ?          │
 *              └────────────┬────────────┘
 *         ┌─────────────────┴─────────────────┐
 *         ▼                                   ▼
 * ┌─────────────────────┐         ┌─────────────────────┐
 * │  DataAnalysisNode   │         │  DocumentNode       │
 * │  - 处理数据分析任务   │         │  - 处理文档任务      │
 * └─────────────────────┘         └─────────────────────┘
 *         │                                   │
 *         └─────────────────┬─────────────────┘
 *                           ▼
 * ┌─────────────────────────────────────────────────────────────┐
 * │  CalculatorNode (计算器工具节点)                            │
 * │  - 执行数学计算                                            │
 * └─────────────────────────────────────────────────────────────┘
 *                           ▼
 * ┌─────────────────────────────────────────────────────────────┐
 * │                    END                                     │
 * └─────────────────────────────────────────────────────────────┘
 */
@Slf4j
@Component
public class ConditionalWorkflow {

    private final CompiledGraph compiledGraph;

    @Autowired
    public ConditionalWorkflow(ChatClient.Builder chatClientBuilder) {
        this.compiledGraph = buildWorkflow(chatClientBuilder);
        log.info("条件工作流构建完成");
    }

    /**
     * 构建工作流
     */
    private CompiledGraph buildWorkflow(ChatClient.Builder chatClientBuilder) {
        // ========== 1. 定义状态策略 ==========
        KeyStrategyFactory keyStrategyFactory = () -> {
            Map<String, KeyStrategy> keyStrategyMap = new HashMap<>();
            // 用户输入
            keyStrategyMap.put("query", new ReplaceStrategy());
            // 分类结果
            keyStrategyMap.put("task_type", new ReplaceStrategy());
            // 分类器响应
            keyStrategyMap.put("classifier_response", new ReplaceStrategy());
            // 数据分析结果
            keyStrategyMap.put("analysis_result", new ReplaceStrategy());
            // 文档处理结果
            keyStrategyMap.put("document_result", new ReplaceStrategy());
            // 计算结果
            keyStrategyMap.put("calculator_result", new ReplaceStrategy());
            return keyStrategyMap;
        };

        // ========== 2. 创建状态图 ==========
        StateGraph stateGraph = new StateGraph(keyStrategyFactory);

        // ========== 3. 添加节点 ==========
        
        // 分类器节点 - 决定执行哪个分支
        stateGraph.addNode("classifier", AsyncNodeAction.node_async(new ClassifierNode(chatClientBuilder)));

        // 数据分析节点
        stateGraph.addNode("data_analysis", AsyncNodeAction.node_async(new DataAnalysisNode(chatClientBuilder)));

        // 文档处理节点
        stateGraph.addNode("document", AsyncNodeAction.node_async(new DocumentNode(chatClientBuilder)));

        // 计算器工具节点
        stateGraph.addNode("calculator", AsyncNodeAction.node_async(new CalculatorNode()));

        // ========== 4. 添加边（控制流） ==========
        
        // 开始 -> 分类器
        stateGraph.addEdge(StateGraph.START, "classifier");

        // 分类器 -> 条件分支
        stateGraph.addConditionalEdges(
            "classifier",
            AsyncEdgeAction.edge_async(new TaskTypeDispatcher()),
            Map.of(
                "data_analysis", "data_analysis",   // task_type == data_analysis
                "document", "document",             // task_type == document_processing
                StateGraph.END, StateGraph.END       // 未知类型结束
            )
        );

        // 数据分析 -> 计算器
        stateGraph.addEdge("data_analysis", "calculator");

        // 文档处理 -> 计算器
        stateGraph.addEdge("document", "calculator");

        // 计算器 -> 结束
        stateGraph.addEdge("calculator", StateGraph.END);

        // ========== 5. 编译图 ==========
        return stateGraph.compile();
    }

    /**
     * 执行工作流
     */
    public OverAllState execute(String userQuery) {
        log.info("执行条件工作流，输入: {}", userQuery);
        
        // 创建初始状态
        OverAllState initialState = new OverAllState();
        initialState.setValue("query", userQuery);
        
        // 执行图
        return compiledGraph.execute(initialState);
    }

    // ==================== 节点实现 ====================

    /**
     * 分类器节点 - 判断任务类型
     */
    public static class ClassifierNode implements AsyncNodeAction {
        private final ChatClient chatClient;

        public ClassifierNode(ChatClient.Builder chatClientBuilder) {
            this.chatClient = chatClientBuilder.build();
        }

        @Override
        public Map<String, Object> apply(OverAllState state) {
            String query = (String) state.getValue("query");
            
            String response = chatClient.prompt()
                    .system("""
                            你是一个智能任务分类器。请分析用户的请求，并返回任务类型。
                            
                            任务类型：
                            - data_analysis: 涉及数据分析、数学计算、统计分析的任务
                            - document_processing: 涉及文档处理、文本分析、文件操作的任务
                            
                            请只返回任务类型名称，不要添加任何其他内容。
                            """)
                    .user(query)
                    .call()
                    .content();

            Map<String, Object> updates = new HashMap<>();
            updates.put("classifier_response", response);
            
            // 标准化任务类型
            String taskType = response.trim().toLowerCase();
            if (taskType.contains("data") || taskType.contains("analysis") || taskType.contains("calcul")) {
                updates.put("task_type", "data_analysis");
            } else if (taskType.contains("document") || taskType.contains("text") || taskType.contains("file")) {
                updates.put("task_type", "document");
            } else {
                updates.put("task_type", StateGraph.END);
            }
            
            return updates;
        }
    }

    /**
     * 数据分析节点
     */
    public static class DataAnalysisNode implements AsyncNodeAction {
        private final ChatClient chatClient;

        public DataAnalysisNode(ChatClient.Builder chatClientBuilder) {
            this.chatClient = chatClientBuilder.build();
        }

        @Override
        public Map<String, Object> apply(OverAllState state) {
            String query = (String) state.getValue("query");
            
            String response = chatClient.prompt()
                    .system("""
                            你是一个数据分析专家。请分析用户的数据相关请求，提供专业的分析和计算建议。
                            
                            擅长：统计分析、趋势预测、数据可视化建议等。
                            """)
                    .user(query)
                    .call()
                    .content();

            Map<String, Object> updates = new HashMap<>();
            updates.put("analysis_result", response);
            return updates;
        }
    }

    /**
     * 文档处理节点
     */
    public static class DocumentNode implements AsyncNodeAction {
        private final ChatClient chatClient;

        public DocumentNode(ChatClient.Builder chatClientBuilder) {
            this.chatClient = chatClientBuilder.build();
        }

        @Override
        public Map<String, Object> apply(OverAllState state) {
            String query = (String) state.getValue("query");
            
            String response = chatClient.prompt()
                    .system("""
                            你是一个文档处理专家。请分析用户的文档处理请求，提供专业的处理方案。
                            
                            擅长：文档内容提取、文本分析、文件格式转换、文档摘要生成等。
                            """)
                    .user(query)
                    .call()
                    .content();

            Map<String, Object> updates = new HashMap<>();
            updates.put("document_result", response);
            return updates;
        }
    }

    /**
     * 计算器工具节点
     */
    public static class CalculatorNode implements AsyncNodeAction {
        @Override
        public Map<String, Object> apply(OverAllState state) {
            String query = (String) state.getValue("query");
            
            // 从查询中提取数学表达式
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
        }

        private String extractExpression(String query) {
            // 简单提取数字和运算符
            return query.replaceAll("[^0-9+\\-*/().]", "");
        }

        private double evaluateExpression(String expression) throws Exception {
            expression = expression.replace(" ", "");
            return (double) new javax.script.ScriptEngineManager()
                    .getEngineByName("JavaScript")
                    .eval(expression);
        }
    }

    /**
     * 任务类型分发器 - 根据 task_type 决定下一个节点
     */
    public static class TaskTypeDispatcher implements AsyncEdgeAction {
        @Override
        public String apply(OverAllState state) {
            String taskType = (String) state.getValue("task_type");
            log.info("任务类型分发: {}", taskType);
            
            if ("data_analysis".equals(taskType)) {
                return "data_analysis";
            } else if ("document".equals(taskType)) {
                return "document";
            } else {
                return StateGraph.END;
            }
        }
    }
}
