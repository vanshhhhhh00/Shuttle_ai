package com.yusof.ai_backend.controller;

import com.yusof.ai_backend.dto.ChatRequest;
import com.yusof.ai_backend.model.ChatSession;
import com.yusof.ai_backend.service.AiService;
import com.yusof.ai_backend.service.ChatService;
import com.yusof.ai_backend.security.JwtUtil;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin
public class AiController {

    private final AiService aiService;
    private final ChatService chatService;
    private final JwtUtil jwtUtil;

    public AiController(AiService aiService, ChatService chatService, JwtUtil jwtUtil) {
        this.aiService = aiService;
        this.chatService = chatService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/session")
    public ChatSession createSession(@RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.extractUserId(token.substring(7));
        return chatService.createSession(userId);
    }

    @GetMapping("/sessions")
    public List<ChatSession> getSessions(@RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.extractUserId(token.substring(7));
        return chatService.getSessions(userId);
    }

    @GetMapping("/session/{id}")
    public List<?> getMessages(@PathVariable Long id) {
        return chatService.getMessages(id);
    }

    @PutMapping("/session/{id}")
    public void rename(@PathVariable Long id, @RequestBody java.util.Map<String, String> payload) {
        chatService.renameSession(id, payload.get("title"));
    }

    @DeleteMapping("/session/{id}")
    public void delete(@PathVariable Long id) {
        chatService.deleteSession(id);
    }

    @PostMapping("/chat")
    public String chat(@RequestBody ChatRequest request,
                       @RequestHeader("Authorization") String token) {

        Long userId = jwtUtil.extractUserId(token.substring(7));

        String response = aiService.process(
                request.getPrompt(),
                userId.toString(),
                request.getProvider()
        );

        chatService.saveChat(
                userId,
                request.getSessionId(),
                request.getPrompt(),
                response,
                request.getProvider()
        );

        return response;
    }

    @GetMapping(value = "/chat-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamChat(@RequestParam String prompt,
                                 @RequestParam String provider,
                                 @RequestHeader("Authorization") String token) {

        SseEmitter emitter = new SseEmitter();
        Long userId = jwtUtil.extractUserId(token.substring(7));

        new Thread(() -> {
            try {
                String fullResponse = aiService.process(prompt, userId.toString(), provider);

                for (char c : fullResponse.toCharArray()) {
                    emitter.send(String.valueOf(c));
                    Thread.sleep(20);
                }

                emitter.complete();

            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        }).start();

        return emitter;
    }
}