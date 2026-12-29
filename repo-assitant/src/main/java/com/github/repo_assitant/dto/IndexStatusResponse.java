package com.github.repo_assitant.dto;

import java.time.Instant;

import com.github.repo_assitant.entity.IndexStatus;

public record IndexStatusResponse(
        Long repositoryId,
        IndexStatus indexStatus,
        int filesTotal,
        int filesProcessed,
        int chunkCount,
        Instant indexedAt,
        String errorMessage
) {
}