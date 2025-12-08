package com.devmetrics.auth.service;

import com.devmetrics.auth.dto.AuthResponse;
import com.devmetrics.auth.dto.GithubCallbackRequest;
import com.devmetrics.auth.dto.RefreshTokenRequest;
import com.devmetrics.auth.dto.UserDTO;
import com.devmetrics.auth.entity.User;
import com.devmetrics.auth.mapper.UserMapper;
import com.devmetrics.auth.repository.UserRepository;
import com.devmetrics.auth.util.JwtTokenProvider;
import com.devmetrics.common.exception.BadRequestException;
import com.devmetrics.common.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class GithubOAuthService {

    private final UserRepository userRepository;
    private final JwtTokenProvider tokenProvider;
    private final UserMapper userMapper;
    private final RestTemplate restTemplate;

    @Value("${github.client.id}")
    private String clientId;

    @Value("${github.client.secret}")
    private String clientSecret;

    @Value("${github.redirect.uri}")
    private String redirectUri;

    @Transactional
    public AuthResponse handleCallback(GithubCallbackRequest request) {
        try {
            // Exchange code for access token
            String accessToken = exchangeCodeForToken(request.getCode());

            // Get user info from GitHub
            Map<String, Object> githubUser = getGithubUserInfo(accessToken);

            // Create or update user
            User user = createOrUpdateUser(githubUser, accessToken);

            // Update last login
            user.setLastLoginAt(LocalDateTime.now());
            userRepository.save(user);

            // Generate JWT tokens
            String jwtToken = tokenProvider.generateToken(user.getUsername());
            String refreshToken = tokenProvider.generateRefreshToken(user.getUsername());

            log.info("GitHub OAuth successful for user: {}", user.getUsername());

            return new AuthResponse(
                    jwtToken,
                    refreshToken,
                    tokenProvider.getExpirationTime(),
                    userMapper.toDTO(user)
            );
        } catch (Exception e) {
            log.error("GitHub OAuth failed", e);
            throw new BadRequestException("GitHub authentication failed: " + e.getMessage());
        }
    }

    private String exchangeCodeForToken(String code) {
        String url = "https://github.com/login/oauth/access_token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.set("Accept", "application/json");

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("code", code);
        body.add("redirect_uri", redirectUri);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        // log.debug("Exchanging code for token with redirect_uri: {}", redirectUri);
        
        ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, request, Map.class);

        if (response.getBody() == null || !response.getBody().containsKey("access_token")) {
            log.error("GitHub response: {}", response.getBody());
            throw new BadRequestException("Failed to get access token from GitHub: " + response.getBody());
        }

        return (String) response.getBody().get("access_token");
    }

    private Map<String, Object> getGithubUserInfo(String accessToken) {
        String url = "https://api.github.com/user";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);
        headers.set("Accept", "application/json");

        HttpEntity<String> request = new HttpEntity<>(headers);

        ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, request, Map.class);

        if (response.getBody() == null) {
            throw new BadRequestException("Failed to get user info from GitHub");
        }

        return response.getBody();
    }

    private User createOrUpdateUser(Map<String, Object> githubUser, String accessToken) {
        String githubId = String.valueOf(githubUser.get("id"));
        String githubUsername = (String) githubUser.get("login");
        String email = (String) githubUser.get("email");
        String name = (String) githubUser.get("name");
        String avatarUrl = (String) githubUser.get("avatar_url");
        String bio = (String) githubUser.get("bio");
        String location = (String) githubUser.get("location");
        String company = (String) githubUser.get("company");
        String websiteUrl = (String) githubUser.get("blog");

        // Find existing user by GitHub ID
        User user = userRepository.findByGithubId(githubId).orElse(null);

        if (user == null) {
            // Create new user
            String username = githubUsername;
            int counter = 1;
            while (userRepository.existsByUsername(username)) {
                username = githubUsername + counter++;
            }

            user = User.builder()
                    .username(username)
                    .email(email != null ? email : githubUsername + "@github.local")
                    .githubId(githubId)
                    .githubUsername(githubUsername)
                    .githubAccessToken(accessToken)
                    .avatarUrl(avatarUrl)
                    .bio(bio)
                    .location(location)
                    .company(company)
                    .websiteUrl(websiteUrl)
                    .isActive(true)
                    .emailVerified(email != null)
                    .build();

            log.info("Creating new user from GitHub OAuth: {}", username);
        } else {
            // Update existing user
            user.setGithubAccessToken(accessToken);
            user.setGithubUsername(githubUsername);
            user.setAvatarUrl(avatarUrl);
            user.setBio(bio);
            user.setLocation(location);
            user.setCompany(company);
            user.setWebsiteUrl(websiteUrl);

            if (email != null && !email.equals(user.getEmail())) {
                user.setEmail(email);
            }

            log.info("Updating existing user from GitHub OAuth: {}", user.getUsername());
        }

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public String getGithubAccessToken(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadRequestException("User not found"));

        if (user.getGithubAccessToken() == null) {
            throw new BadRequestException("User has not connected GitHub account");
        }

        return user.getGithubAccessToken();
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();

        if (!tokenProvider.validateToken(refreshToken)) {
            throw new UnauthorizedException("Invalid refresh token");
        }

        String username = tokenProvider.getUsernameFromToken(refreshToken);
        User user = userRepository.findActiveByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        // Generate new access token
        String newAccessToken = tokenProvider.generateToken(username);
        String newRefreshToken = tokenProvider.generateRefreshToken(username);

        return new AuthResponse(
                newAccessToken,
                newRefreshToken,
                tokenProvider.getExpirationTime(),
                userMapper.toDTO(user)
        );
    }

    @Transactional(readOnly = true)
    public UserDTO getCurrentUser(String username) {
        User user = userRepository.findActiveByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        return userMapper.toDTO(user);
    }
}
