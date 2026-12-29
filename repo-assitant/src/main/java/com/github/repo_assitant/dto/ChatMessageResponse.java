package com.github.repo_assitant.dto;
import java.time.Instant;
import java.util.List;

import com.github.repo_assitant.entity.MessageRole;

public record ChatMessageResponse(
        Long id,
        MessageRole role,
        String content,
        List<CitationDto> citations,
        Instant createdAt) {
}