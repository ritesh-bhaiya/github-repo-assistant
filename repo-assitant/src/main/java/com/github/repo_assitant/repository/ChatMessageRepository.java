package com.github.repo_assitant.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.repo_assitant.entity.ChatMessage;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findBySessionIdOrderByCreatedAtAsc(Long sessionId);
}