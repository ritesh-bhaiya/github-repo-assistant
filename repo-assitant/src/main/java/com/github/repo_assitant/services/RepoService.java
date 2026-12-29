package com.github.repo_assitant.services;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.github.repo_assitant.dto.IndexStatusResponse;
import com.github.repo_assitant.dto.RepositoryResponse;
import com.github.repo_assitant.entity.Repository;
import com.github.repo_assitant.entity.User;
import com.github.repo_assitant.exceptions.NotFoundException;
import com.github.repo_assitant.repository.RepositoryRepository;
import com.github.repo_assitant.services.github.GithubApiClient;



@Service
public class RepoService {

    private final RepositoryRepository repositoryRepository;
    private final UserService userService;
    private final GithubApiClient githubApiClient;

    public RepoService(
            RepositoryRepository repositoryRepository,
            UserService userService,
            GithubApiClient githubApiClient
    ) {
        this.repositoryRepository = repositoryRepository;
        this.userService = userService;
        this.githubApiClient = githubApiClient;
    }

    @Transactional
    public List<RepositoryResponse> syncAndListRepo(Long userId) {
        User user = userService.requireById(userId);
        String token = userService.decryptAccessToken(user);
        List<Map<String, Object>> remoteRepos = githubApiClient.listUserRepos(token);

        List<Repository> saved = new ArrayList<>();

        for (Map<String, Object> remote : remoteRepos) {
            Long githubRepoId = toLong(remote.get("id"));

            Repository repo = repositoryRepository
                    .findByUserIdAndGithubRepoId(userId, githubRepoId)
                    .orElseGet(Repository::new);

            String fullName = asString(remote.get("full_name"));
            if (fullName == null) {
                throw new IllegalStateException(
                        "GitHub repository " + githubRepoId + " has no full_name");
            }
            String[] parts = fullName.split("/", 2);

            repo.setUserId(userId);
            repo.setGithubRepoId(githubRepoId);
            repo.setOwner(parts.length > 1 ? parts[0] : ownerLogin(remote));
            repo.setName(parts.length > 1 ? parts[1] : asString(remote.get("name")));
            repo.setFullName(fullName);
            repo.setPrivate(Boolean.TRUE.equals(remote.get("private")));

            String defaultBranch = asString(remote.get("default_branch"));
            repo.setDefaultBranch(defaultBranch != null ? defaultBranch : "main");

            repo.setLanguage(asString(remote.get("language")));
            repo.setHtmlUrl(asString(remote.get("html_url")));
            repo.setDescription(asString(remote.get("description")));
            repo.setUpdatedAt(Instant.now());

            saved.add(repositoryRepository.save(repo));
        }

        return saved.stream()
                .sorted((a, b) -> a.getFullName().compareToIgnoreCase(b.getFullName()))
               .map(RepositoryResponse::from)
                .toList();
    }

 @Transactional(readOnly = true)
public IndexStatusResponse status(Long repoId, Long userId) {
    Repository repo = requireOwned(repoId, userId);

    return new IndexStatusResponse(
            repo.getId(),
            repo.getIndexStatus(),
            repo.getFilesTotal(),
            repo.getFilesProcessed(),
            repo.getChunkCount(),
            repo.getIndexedAt(),
            repo.getErrorMessage()
    );
}
    private static String ownerLogin(Map<String, Object> remote) {
        if (remote.get("owner") instanceof Map<?, ?> owner) {
            return asString(owner.get("login"));
        }
        return null;
    }

    private static String asString(Object value) {
        return value != null ? String.valueOf(value) : null;
    }

    private static Long toLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        return Long.parseLong(String.valueOf(value));
    }

    @Transactional(readOnly = true)
public List<RepositoryResponse> listStored(Long userId) {
    return repositoryRepository.findByUserIdOrderByFullNameAsc(userId)
            .stream()
            .map(RepositoryResponse::from)
            .toList();
}

@Transactional(readOnly = true)
public Repository requireOwned(Long repoId, Long userId) {
    return repositoryRepository.findByIdAndUserId(repoId, userId)
            .orElseThrow(() -> new NotFoundException("Repository not found"));
}
}