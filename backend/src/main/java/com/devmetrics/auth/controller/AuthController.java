package com.devmetrics.auth.controller;

import com.devmetrics.auth.dto.*;
import com.devmetrics.auth.service.GithubOAuthService;
import com.devmetrics.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication and registration endpoints")
public class AuthController {

    private final GithubOAuthService githubOAuthService;

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        AuthResponse response = githubOAuthService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully", response));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user")
    public ResponseEntity<ApiResponse<UserDTO>> getCurrentUser(Authentication authentication) {
        UserDTO user = githubOAuthService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", user));
    }

    @GetMapping("/github/callback")
    @Operation(summary = "GitHub OAuth callback")
    public ResponseEntity<ApiResponse<AuthResponse>> githubCallback(
            @RequestParam String code,
            @RequestParam(required = false) String state) {
        GithubCallbackRequest request = GithubCallbackRequest.builder()
                .code(code)
                .state(state)
                .build();
        AuthResponse response = githubOAuthService.handleCallback(request);
        return ResponseEntity.ok(ApiResponse.success("GitHub authentication successful", response));
    }

    @GetMapping("/github/login-url")
    @Operation(summary = "Get GitHub OAuth login URL")
    public ResponseEntity<ApiResponse<String>> getGithubLoginUrl() {
        // This would be implemented in frontend, but we can provide the template
        String url = "https://github.com/login/oauth/authorize?client_id={clientId}&redirect_uri={redirectUri}&scope=repo,user";
        return ResponseEntity.ok(ApiResponse.success("GitHub login URL", url));
    }
}
