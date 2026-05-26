package com.alibaba.ai.workflow.service;

import com.alibaba.ai.workflow.ConditionalWorkflow.WorkflowResult;

/**
 * 工作流服务接口
 */
public interface WorkflowService {

    /**
     * 执行条件工作流
     * @param userQuery 用户请求
     * @return 工作流执行结果
     */
    WorkflowResult executeConditionalWorkflow(String userQuery);

    /**
     * 获取工作流状态
     */
    WorkflowStatus getStatus();

    /**
     * 工作流状态信息
     */
    record WorkflowStatus(
        String status,
        String workflowName,
        String[] agents,
        String[] tools
    ) {}
}
