package com.github.repo_assitant.dto;

import java.time.Instant;

import com.github.repo_assitant.entity.IndexStatus;
import com.github.repo_assitant.entity.Repository;

public record RepositoryResponse(
        Long id,
        Long githubRepoId,
        String owner,
        String name,
        String fullName,
        boolean isPrivate,
        String defaultBranch,
        String language,
        String htmlUrl,
        String description,
        IndexStatus indexStatus,
        Instant indexedAt,
        int chunkCount,
        int filesTotal,
        int filesProcessed,
        String errorMessage
) {
    public static RepositoryResponse from(Repository repo) {
        return new RepositoryResponse(
                repo.getId(), repo.getGithubRepoId(), repo.getOwner(),
                repo.getName(), repo.getFullName(), repo.isPrivate(),
                repo.getDefaultBranch(), repo.getLanguage(), repo.getHtmlUrl(),
                repo.getDescription(), repo.getIndexStatus(), repo.getIndexedAt(),
                repo.getChunkCount(), repo.getFilesTotal(),
                repo.getFilesProcessed(), repo.getErrorMessage());
    }
}