package com.github.repo_assitant.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.repo_assitant.entity.Repository;

public interface RepositoryRepository extends JpaRepository<Repository,Long> {

    List<Repository> findByUserIdOrderByFullNameAsc(Long userId);

    Optional<Repository> findByIdAndUserId(Long id, Long userId);

    Optional<Repository> findByUserIdAndGithubRepoId(Long userId, Long githubRepoId);
}