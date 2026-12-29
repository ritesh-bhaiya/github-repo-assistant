package com.github.repo_assitant.controller;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.github.repo_assitant.dto.ChatMessageRequest;
import com.github.repo_assitant.dto.ChatMessageResponse;
import com.github.repo_assitant.dto.ChatSessionResponse;
import com.github.repo_assitant.dto.CreateChatSessionRequest;
import com.github.repo_assitant.security.CurrentUser;
import com.github.repo_assitant.services.indexing.ChatService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final CurrentUser currentUser;
    private final ChatService chatService;

    public ChatController(CurrentUser currentUser, ChatService chatService) {
        this.currentUser = currentUser;
        this.chatService = chatService;
    }

    @PostMapping("/sessions")
    public ResponseEntity<ChatSessionResponse> createSession(
            @Valid @RequestBody CreateChatSessionRequest request) {
        Long userId = currentUser.require().getId();
        return ResponseEntity.ok(chatService.createSession(userId, request));
    }

    @GetMapping("/sessions")
    public List<ChatSessionResponse> listSessions(@RequestParam Long repositoryId) {
        Long userId = currentUser.require().getId();
        return chatService.listSessions(userId, repositoryId);
    }

    @GetMapping("/sessions/{id}")
    public List<ChatMessageResponse> getMessages(@PathVariable Long id) {
        Long userId = currentUser.require().getId();
        return chatService.getMessages(userId, id);
    }

    @PostMapping(value = "/sessions/{id}/messages", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter sendMessage(
            @PathVariable Long id,
            @Valid @RequestBody ChatMessageRequest request) {
        Long userId = currentUser.require().getId();
        return chatService.streamReply(userId, id, request.content());
    }
}