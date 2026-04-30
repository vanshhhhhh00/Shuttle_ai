package com.yusof.ai_backend.repository;

import com.yusof.ai_backend.model.ChatHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatRepository extends JpaRepository<ChatHistory, Long> {

    List<ChatHistory> findBySessionId(Long sessionId);

    List<ChatHistory> findByUserId(Long userId);
}