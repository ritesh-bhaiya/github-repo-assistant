package com.github.repo_assitant.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.repo_assitant.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
     
    Optional<User>  findByGithubId(Long githubId);

}
