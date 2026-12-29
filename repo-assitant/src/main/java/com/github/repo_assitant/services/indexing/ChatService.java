package com.github.repo_assitant.services.indexing;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.github.repo_assitant.dto.ChatMessageResponse;
import com.github.repo_assitant.dto.ChatSessionResponse;
import com.github.repo_assitant.dto.CreateChatSessionRequest;
import com.github.repo_assitant.entity.ChatMessage;
import com.github.repo_assitant.entity.ChatSession;
import com.github.repo_assitant.entity.IndexStatus;
import com.github.repo_assitant.entity.MessageRole;
import com.github.repo_assitant.entity.Repository;
import com.github.repo_assitant.exceptions.BadRequestException;
import com.github.repo_assitant.exceptions.NotFoundException;
import com.github.repo_assitant.repository.ChatMessageRepository;
import com.github.repo_assitant.repository.ChatSessionRepository;
import com.github.repo_assitant.services.RepoService;
import com.github.repo_assitant.services.ai.ChatPromptBuilder;
import com.github.repo_assitant.services.ai.ChatStreamHandler;
import com.github.repo_assitant.services.ai.CitationMapper;
import com.github.repo_assitant.services.ai.CodeContextRetriever;

@Service
public class ChatService {

    private final ChatSessionRepository chatSessionRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final RepoService repoService;
    private final CodeContextRetriever codeContextRetriever;
    private final ChatPromptBuilder chatPromptBuilder;
    private final ChatStreamHandler chatStreamHandler;
    private final CitationMapper citationMapper;

    public ChatService(ChatSessionRepository chatSessionRepository,
                       ChatMessageRepository chatMessageRepository,
                       RepoService repoService,
                       CodeContextRetriever codeContextRetriever,
                       ChatPromptBuilder chatPromptBuilder,
                       ChatStreamHandler chatStreamHandler,
                       CitationMapper citationMapper) {
        this.chatSessionRepository = chatSessionRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.repoService = repoService;
        this.codeContextRetriever = codeContextRetriever;
        this.chatPromptBuilder = chatPromptBuilder;
        this.chatStreamHandler = chatStreamHandler;
        this.citationMapper = citationMapper;
    }

    @Transactional
    public ChatSessionResponse createSession(Long userId, CreateChatSessionRequest request) {
        Repository repo = repoService.requireOwned(request.repositoryId(), userId);
        if (repo.getIndexStatus() != IndexStatus.READY) {
            throw new BadRequestException("Repository must be indexed before starting a chat");
        }

        String title = request.title() != null && !request.title().isBlank()
                ? request.title()
                : "Chat with " + repo.getFullName();

        ChatSession session = new ChatSession(null, userId, repo.getId(), title, null);
        session = chatSessionRepository.save(session);
        return toSessionResponse(session);
    }

    @Transactional(readOnly = true)
    public List<ChatSessionResponse> listSessions(Long userId, Long repositoryId) {
        repoService.requireOwned(repositoryId, userId);
        return chatSessionRepository
                .findByUserIdAndRepositoryIdOrderByCreatedAtDesc(userId, repositoryId)
                .stream()
                .map(this::toSessionResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ChatMessageResponse> getMessages(Long userId, Long sessionId) {
        ChatSession session = requireSession(userId, sessionId);
        return chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(session.getId()).stream()
                .map(this::toMessageResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ChatSession requireSession(Long userId, Long sessionId) {
        return chatSessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new NotFoundException("Chat session not found"));
    }

    public SseEmitter streamReply(Long userId, Long sessionId, String userContent) {
        // 1. Ensure the session exists and the repo is indexed
        ChatSession session = requireSession(userId, sessionId);
        Repository repo = repoService.requireOwned(session.getRepositoryId(), userId);
        if (repo.getIndexStatus() != IndexStatus.READY) {
            throw new BadRequestException("Repository is not ready for chat");
        }

        // 2. Persist the user's message
        ChatMessage userMessage = chatMessageRepository.save(new ChatMessage(
                null, session.getId(), MessageRole.USER, userContent, null, null));

        // 3. RAG retrieval: find code chunks similar to the question
        var retrievedContext = codeContextRetriever.retrieve(repo.getId(), userContent);

        // 4. Build LLM prompts from retrieved context + question
        String systemPrompt = chatPromptBuilder.systemPrompt(repo.getFullName());
        String userPrompt = chatPromptBuilder.userPrompt(retrievedContext.contextText(), userContent);

        // 5. Stream OpenAI response to the client (SSE)
        return chatStreamHandler.stream(
                session.getId(),
                toMessageResponse(userMessage),
                retrievedContext.citations(),
                systemPrompt,
                userPrompt);
    }

    private ChatSessionResponse toSessionResponse(ChatSession session) {
        return new ChatSessionResponse(
                session.getId(),
                session.getRepositoryId(),
                session.getTitle(),
                session.getCreatedAt());
    }

    private ChatMessageResponse toMessageResponse(ChatMessage message) {
        return new ChatMessageResponse(
                message.getId(),
                message.getRole(),
                message.getContent(),
                citationMapper.fromJson(message.getCitations()),
                message.getCreatedAt());
    }
}