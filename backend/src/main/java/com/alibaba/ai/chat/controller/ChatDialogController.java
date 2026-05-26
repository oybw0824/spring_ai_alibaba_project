package com.alibaba.ai.chat.controller;

import com.alibaba.ai.chat.dto.ChatRequestDTO;
import com.alibaba.ai.chat.entity.ChatDialog;
import com.alibaba.ai.chat.service.ChatDialogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatDialogController {

    private final ChatDialogService chatDialogService;

    @PostMapping("/dialog")
    public ChatDialog createDialog(@RequestBody Map<String, Object> params) {
        return chatDialogService.createDialog(params);
    }

    @PutMapping("/dialog/{id}")
    public ChatDialog updateDialog(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        return chatDialogService.updateDialog(id, params);
    }

    @DeleteMapping("/dialog/{id}")
    public void deleteDialog(@PathVariable Long id) {
        chatDialogService.deleteDialog(id);
    }

    @GetMapping("/dialog/{id}")
    public ChatDialog getDialog(@PathVariable Long id) {
        return chatDialogService.getDialog(id);
    }

    @GetMapping("/dialog")
    public List<ChatDialog> listDialogs(@RequestParam(required = false) Long agentId) {
        return chatDialogService.listDialogs(agentId);
    }

    @PostMapping("/dialog/{id}/message")
    public Map<String, Object> sendMessage(@PathVariable Long id, @RequestBody ChatRequestDTO request) {
        return chatDialogService.sendMessage(id, request);
    }

    @GetMapping("/dialog/{id}/history")
    public List<Map<String, Object>> getHistory(@PathVariable Long id) {
        return chatDialogService.getHistory(id);
    }

    @PostMapping("/dialog/{id}/clear")
    public void clearHistory(@PathVariable Long id) {
        chatDialogService.clearHistory(id);
    }

    @PostMapping("/dialog/{id}/summary")
    public Map<String, Object> summarize(@PathVariable Long id) {
        return chatDialogService.summarize(id);
    }

    @PostMapping("/completion")
    public Map<String, Object> completion(@RequestBody ChatRequestDTO request) {
        return chatDialogService.completion(request);
    }

    @PostMapping("/stream")
    public void stream(@RequestBody ChatRequestDTO request) {
        chatDialogService.stream(request);
    }
}
