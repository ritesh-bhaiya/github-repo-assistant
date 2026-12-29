package com.github.repo_assitant.security;

import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import com.github.repo_assitant.entity.User;
import com.github.repo_assitant.services.UserService;

@Service
public class GitHubOAuth2UserService
        implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final UserService userService;
    private final DefaultOAuth2UserService delegate =
            new DefaultOAuth2UserService();

    public GitHubOAuth2UserService(UserService userService) {
        this.userService = userService;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest)
            throws OAuth2AuthenticationException {

        OAuth2User githubUser = delegate.loadUser(userRequest);
        String accessToken = userRequest.getAccessToken().getTokenValue();

        String scopes = userRequest.getAccessToken().getScopes()
                .stream()
                .collect(Collectors.joining(","));

        Map<String, Object> attributes = githubUser.getAttributes();

        User user = userService.upsertFromGitHub(
                attributes,
                accessToken,
                scopes
        );

        return new AppUserPrincipal(user, attributes);
    }
}