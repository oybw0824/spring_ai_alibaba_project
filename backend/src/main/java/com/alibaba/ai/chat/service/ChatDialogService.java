package com.alibaba.ai.chat.service;

import com.alibaba.ai.chat.dto.ChatRequestDTO;
import com.alibaba.ai.chat.entity.ChatDialog;

import java.util.List;
import java.util.Map;

public interface ChatDialogService {

    ChatDialog createDialog(Map<String, Object> params);

    ChatDialog updateDialog(Long id, Map<String, Object> params);

    void deleteDialog(Long id);

    ChatDialog getDialog(Long id);

    List<ChatDialog> listDialogs(Long agentId);

    Map<String, Object> sendMessage(Long dialogId, ChatRequestDTO request);

    List<Map<String, Object>> getHistory(Long dialogId);

    void clearHistory(Long dialogId);

    Map<String, Object> summarize(Long dialogId);

    Map<String, Object> completion(ChatRequestDTO request);

    void stream(ChatRequestDTO request);
}
