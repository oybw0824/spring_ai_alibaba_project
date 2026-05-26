package com.alibaba.ai.agent.service;

import com.alibaba.ai.agent.dto.AgentDTO;
import com.alibaba.ai.agent.entity.Agent;
import com.alibaba.ai.common.dto.PageResult;

import java.util.List;
import java.util.Map;

public interface AgentService {

    Agent create(AgentDTO agentDTO);

    Agent update(Long id, AgentDTO agentDTO);

    void delete(Long id);

    Agent getById(Long id);

    List<Agent> list(AgentDTO query);

    PageResult<Agent> page(AgentDTO query, int page, int size);

    void changeStatus(Long id, Agent.AgentStatus status);

    Agent clone(Long id, String newName);

    Map<String, Object> getVersionInfo(Long id);

    void rollback(Long id, Integer version);

    Map<String, Object> publish(Long id, String grayConfig);

    void offline(Long id);
}
