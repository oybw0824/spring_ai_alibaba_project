package com.alibaba.ai.workflow.service.impl;

import com.alibaba.ai.workflow.ConditionalWorkflow;
import com.alibaba.ai.workflow.ConditionalWorkflow.WorkflowResult;
import com.alibaba.ai.workflow.service.WorkflowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 工作流服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowServiceImpl implements WorkflowService {

    private final ConditionalWorkflow conditionalWorkflow;

    @Override
    public WorkflowResult executeConditionalWorkflow(String userQuery) {
        log.debug("执行条件工作流: {}", userQuery);
        return conditionalWorkflow.execute(userQuery);
    }

    @Override
    public WorkflowStatus getStatus() {
        return new WorkflowStatus(
            "running",
            "conditional-workflow",
            new String[]{
                "classifier-agent",
                "data-analysis-agent",
                "document-processing-agent"
            },
            new String[]{"CalculatorTool"}
        );
    }
}
