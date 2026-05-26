package com.alibaba.ai.chat.service.impl;

import com.alibaba.ai.chat.dto.ChatRequestDTO;
import com.alibaba.ai.chat.entity.ChatDialog;
import com.alibaba.ai.chat.repository.ChatDialogRepository;
import com.alibaba.ai.chat.service.ChatDialogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ChatDialogServiceImpl implements ChatDialogService {

    private final ChatDialogRepository chatDialogRepository;

    @Override
    @Transactional
    public ChatDialog createDialog(Map<String, Object> params) {
        ChatDialog dialog = new ChatDialog();
        dialog.setAgentId(((Number) params.get("agentId")).longValue());
        dialog.setUserId(((Number) params.getOrDefault("userId", 0)).longValue());
        dialog.setDialogName((String) params.get("dialogName"));
        return chatDialogRepository.save(dialog);
    }

    @Override
    @Transactional
    public ChatDialog updateDialog(Long id, Map<String, Object> params) {
        ChatDialog dialog = chatDialogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dialog not found"));
        if (params.containsKey("dialogName")) {
            dialog.setDialogName((String) params.get("dialogName"));
        }
        return chatDialogRepository.save(dialog);
    }

    @Override
    @Transactional
    public void deleteDialog(Long id) {
        ChatDialog dialog = chatDialogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dialog not found"));
        dialog.setIsDeleted(true);
        chatDialogRepository.save(dialog);
    }

    @Override
    public ChatDialog getDialog(Long id) {
        return chatDialogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dialog not found"));
    }

    @Override
    public List<ChatDialog> listDialogs(Long agentId) {
        if (agentId != null) {
            return chatDialogRepository.findByAgentIdAndIsDeletedFalse(agentId);
        }
        return chatDialogRepository.findByIsDeletedFalse();
    }

    @Override
    public Map<String, Object> sendMessage(Long dialogId, ChatRequestDTO request) {
        Map<String, Object> result = new HashMap<>();
        result.put("dialogId", dialogId);
        result.put("message", request.getMessage());
        result.put("response", "This is a response");
        result.put("status", "success");
        return result;
    }

    @Override
    public List<Map<String, Object>> getHistory(Long dialogId) {
        return Collections.emptyList();
    }

    @Override
    public void clearHistory(Long dialogId) {
        // 清空历史记录
    }

    @Override
    public Map<String, Object> summarize(Long dialogId) {
        Map<String, Object> result = new HashMap<>();
        result.put("dialogId", dialogId);
        result.put("summary", "对话摘要");
        return result;
    }

    @Override
    public Map<String, Object> completion(ChatRequestDTO request) {
        Map<String, Object> result = new HashMap<>();
        result.put("message", request.getMessage());
        result.put("completion", "This is a completion");
        return result;
    }

    @Override
    public void stream(ChatRequestDTO request) {
        // 流式响应
    }
}
