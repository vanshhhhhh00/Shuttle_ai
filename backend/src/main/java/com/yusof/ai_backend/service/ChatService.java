package com.yusof.ai_backend.service;

import com.yusof.ai_backend.model.ChatHistory;
import com.yusof.ai_backend.model.ChatSession;
import com.yusof.ai_backend.repository.ChatRepository;
import com.yusof.ai_backend.repository.ChatSessionRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    private final ChatRepository chatRepo;
    private final ChatSessionRepository sessionRepo;

    public ChatService(ChatRepository chatRepo, ChatSessionRepository sessionRepo) {
        this.chatRepo = chatRepo;
        this.sessionRepo = sessionRepo;
    }

    public ChatSession createSession(Long userId) {
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setTitle("New Chat");
        return sessionRepo.save(session);
    }

    public void saveChat(Long userId, Long sessionId, String prompt, String response, String provider) {

        ChatHistory chat = new ChatHistory();
        chat.setUserId(userId);
        chat.setSessionId(sessionId);
        chat.setPrompt(prompt);
        chat.setResponse(response);
        chat.setProvider(provider);

        chatRepo.save(chat);

        //  Auto title
        ChatSession session = sessionRepo.findById(sessionId).orElse(null);
        if (session != null && "New Chat".equals(session.getTitle())) {
            session.setTitle(prompt.substring(0, Math.min(20, prompt.length())));
            sessionRepo.save(session);
        }
    }

    public List<ChatSession> getSessions(Long userId) {
        return sessionRepo.findByUserId(userId);
    }

    public List<ChatHistory> getMessages(Long sessionId) {
        return chatRepo.findBySessionId(sessionId);
    }

    public void renameSession(Long id, String title) {
        ChatSession session = sessionRepo.findById(id).orElseThrow();
        session.setTitle(title);
        sessionRepo.save(session);
    }

    public void deleteSession(Long id) {
        chatRepo.deleteAll(chatRepo.findBySessionId(id));
        sessionRepo.deleteById(id);
    }
}