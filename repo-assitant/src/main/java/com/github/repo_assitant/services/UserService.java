package com.github.repo_assitant.services;

import java.util.Map;

import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.github.repo_assitant.entity.User;
import com.github.repo_assitant.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final TextEncryptor textEncryptor;

    public UserService(UserRepository userRepository, TextEncryptor textEncryptor) {
        this.userRepository = userRepository;
        this.textEncryptor = textEncryptor;
    }

    @Transactional
    public User upsertFromGitHub(
            Map<String, Object> attributes,
            String accessToken,
            String scopes) {

        Long githubId = toLong(attributes.get("id"));
        String login = String.valueOf(attributes.get("login"));

        String name = attributes.get("name") != null
                ? String.valueOf(attributes.get("name"))
                : login;

        String avatarUrl = attributes.get("avatar_url") != null
                ? String.valueOf(attributes.get("avatar_url"))
                : null;

        User user = userRepository.findByGithubId(githubId)
                .orElseGet(User::new);

        user.setGithubId(githubId);
        user.setGithubUsername(login);
        user.setDisplayName(name);
        user.setAvatarUrl(avatarUrl);
        user.setAccessToken(textEncryptor.encrypt(accessToken));
        user.setTokenScopes(scopes);

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User requireById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public String decryptAccessToken(User user) {
        return textEncryptor.decrypt(user.getAccessToken());
    }

    private static Long toLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value instanceof String string) {
            return Long.valueOf(string);
        }
        throw new IllegalArgumentException("GitHub profile is missing a valid id");
    }
     
}