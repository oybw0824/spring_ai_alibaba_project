package com.alibaba.ai.chat.repository;

import com.alibaba.ai.chat.entity.ChatDialog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatDialogRepository extends JpaRepository<ChatDialog, Long> {

    List<ChatDialog> findByIsDeletedFalse();

    List<ChatDialog> findByAgentIdAndIsDeletedFalse(Long agentId);

    List<ChatDialog> findByUserIdAndIsDeletedFalse(Long userId);
}
