package com.github.repo_assitant.services.indexing;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.slf4j.LoggerFactory;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.github.repo_assitant.entity.IndexStatus;
import com.github.repo_assitant.entity.Repository;
import com.github.repo_assitant.exceptions.BadRequestException;
import com.github.repo_assitant.exceptions.NotFoundException;
import com.github.repo_assitant.repository.RepositoryRepository;
import com.github.repo_assitant.services.UserService;
import com.github.repo_assitant.services.ai.RagSettings;
import com.github.repo_assitant.services.github.GithubApiClient;
import com.github.repo_assitant.services.github.GithubRateLimiter;
import org.springframework.ai.document.Document;

import jakarta.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Service
public class IndexingService {
    private static final int VECTOR_BATCH_SIZE = 32;
    private static final int PROGRESS_EVERY_N_FILES = 5;
    private static final Logger log = LoggerFactory.getLogger(IndexingService.class);
    private final RepositoryRepository repositoryRepository;
    private final UserService userService;
    private final GithubApiClient gitHubApiClient;
    private final CodeFileFilter fileFilter;
    private final CodeChunker codeChunker;
    private final GithubRateLimiter rateLimiter;
    private final VectorStore vectorStore;
    public IndexingService(
        RepositoryRepository repositoryRepository,
        UserService userService,
        GithubApiClient gitHubApiClient,
        CodeFileFilter fileFilter,
        CodeChunker codeChunker,
        GithubRateLimiter rateLimiter,
        VectorStore vectorStore) {
    this.repositoryRepository = repositoryRepository;
    this.userService = userService;
    this.gitHubApiClient = gitHubApiClient;
    this.fileFilter = fileFilter;
    this.codeChunker = codeChunker;
    this.rateLimiter = rateLimiter;
    this.vectorStore = vectorStore;
}

    @Value("${app.indexing.max-file-bytes:102400}")
    private long maxFileBytes;

    public Repository startIndexing(Long repoId, Long userId) {
        Repository repo = repositoryRepository.findByIdAndUserId(repoId, userId)
                .orElseThrow(() -> new NotFoundException("Repository not found"));

        if (repo.getIndexStatus() == IndexStatus.INDEXING) {
            throw new BadRequestException("Repository is already being indexed");
        }

        repo.setIndexStatus(IndexStatus.INDEXING);
        repo.setFilesProcessed(0);
        repo.setFilesTotal(0);
        repo.setChunkCount(0);
        repo.setErrorMessage(null);
        repo.setUpdatedAt(Instant.now());
        return repositoryRepository.save(repo);
    }

    @Async("indexingExecutor")
    public void indexAsync(Long repoId, Long userId) {
        try {
            doIndex(repoId, userId);
        } catch (Exception ex) {
            log.error("Indexing failed for repo {}", repoId, ex);
            markFailed(repoId, ex.getMessage());
        }
    }

   private void doIndex(Long repoId, Long userId) {
    Repository repo = repositoryRepository.findById(repoId)
            .orElseThrow(() -> new NotFoundException("Repository not found"));
    String token = userService.decryptAccessToken(userService.requireById(userId));

    deleteExistingVectors(repoId.toString());

    Map<String, Object> tree = gitHubApiClient.getRepoTree(
            token, repo.getOwner(), repo.getName(), repo.getDefaultBranch());
    List<String> filePaths = listIndexableFiles(tree);

    updateProgress(repoId, filePaths.size(), 0, 0, IndexStatus.INDEXING, null);

    List<Document> batch = new ArrayList<>();
    int processed = 0;
    int totalChunks = 0;

    for (String path : filePaths) {
        try {
            String content = gitHubApiClient.getFileContent(
                    token, repo.getOwner(), repo.getName(), path);
            List<Document> chunks = codeChunker.chunkFile(repoId.toString(), path, content);
            batch.addAll(chunks);
            totalChunks += chunks.size();
            if (batch.size() >= VECTOR_BATCH_SIZE) {
                vectorStore.add(batch);
                batch.clear();
            }
        } catch (Exception ex) {
            log.warn("Skipping file {} in {}: {}", path, repo.getFullName(), ex.getMessage());
        }

        processed++;
        if (processed % PROGRESS_EVERY_N_FILES == 0 || processed == filePaths.size()) {
            updateProgress(repoId, filePaths.size(), processed, totalChunks, IndexStatus.INDEXING, null);
        }
        rateLimiter.pause();
    }

    if (!batch.isEmpty()) {
        vectorStore.add(batch);
    }

    markReady(repoId, filePaths.size(), processed, totalChunks, repo.getFullName());
}

@SuppressWarnings("unchecked")
private List<String> listIndexableFiles(Map<String, Object> tree) {
    if (tree == null || tree.get("tree") == null) {
        return List.of();
    }

    List<Map<String, Object>> entries = (List<Map<String, Object>>) tree.get("tree");
    return entries.stream()
            .filter(entry -> "blob".equals(String.valueOf(entry.get("type"))))
            .filter(entry -> {
                String path = String.valueOf(entry.get("path"));
                long size = entry.get("size") instanceof Number n ? n.longValue() : 0L;
                return fileFilter.isEligible(path, size, maxFileBytes);
            })
            .map(entry -> String.valueOf(entry.get("path")))
            .toList();
}

private void deleteExistingVectors(String repoId) {
    try {
        var filter = new FilterExpressionBuilder().eq(RagSettings.METADATA_REPO_ID, repoId).build();
        vectorStore.delete(filter);
    } catch (Exception ex) {
        log.warn("Could not delete existing vectors for repo {}: {}", repoId, ex.getMessage());
    }
}

@Transactional
protected void updateProgress(Long repoId, int total, int processed, int chunks,
        IndexStatus status, String error) {
    repositoryRepository.findById(repoId).ifPresent(repo -> {
        repo.setFilesTotal(total);
        repo.setFilesProcessed(processed);
        repo.setChunkCount(chunks);
        repo.setIndexStatus(status);
        repo.setErrorMessage(error);
        repo.setUpdatedAt(Instant.now());
        repositoryRepository.save(repo);
    });
}

@Transactional
protected void markReady(Long repoId, int totalFiles, int processedFiles, int totalChunks,
        String fullName) {
    repositoryRepository.findById(repoId).ifPresent(repo -> {
        repo.setIndexStatus(IndexStatus.READY);
        repo.setFilesTotal(totalFiles);
        repo.setFilesProcessed(processedFiles);
        repo.setChunkCount(totalChunks);
        repo.setIndexedAt(Instant.now());
        repo.setErrorMessage(null);
        repo.setUpdatedAt(Instant.now());
        repositoryRepository.save(repo);
    });
    log.info("Indexed {} files ({} chunks) for {}", processedFiles, totalChunks, fullName);
}

// My own version: not shown in the screenshots
private void markFailed(Long repoId, String message) {
    repositoryRepository.findById(repoId).ifPresent(repo -> {
        repo.setIndexStatus(IndexStatus.FAILED);
        repo.setErrorMessage(message);
        repo.setUpdatedAt(Instant.now());
        repositoryRepository.save(repo);
    });
}
}