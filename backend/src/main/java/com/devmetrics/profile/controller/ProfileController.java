package com.devmetrics.profile.controller;

import com.devmetrics.common.dto.ApiResponse;
import com.devmetrics.profile.dto.PrivacySettingsDTO;
import com.devmetrics.profile.dto.PublicUserProfileDTO;
import com.devmetrics.profile.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "User Profile", description = "Public and private profile management")
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping("/public/users/{username}")
    @Operation(summary = "Get public user profile (no auth required)")
    public ResponseEntity<ApiResponse<PublicUserProfileDTO>> getPublicProfile(
            @PathVariable String username,
            Authentication authentication) {
        
        String requestingUser = authentication != null ? authentication.getName() : null;
        PublicUserProfileDTO profile = profileService.getPublicProfile(username, requestingUser);
        
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved successfully", profile));
    }

    @GetMapping("/profile/privacy")
    @Operation(summary = "Get current user's privacy settings")
    public ResponseEntity<ApiResponse<PrivacySettingsDTO>> getPrivacySettings(Authentication authentication) {
        PrivacySettingsDTO settings = profileService.getPrivacySettings(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Privacy settings retrieved", settings));
    }

    @PutMapping("/profile/privacy")
    @Operation(summary = "Update privacy settings")
    public ResponseEntity<ApiResponse<PrivacySettingsDTO>> updatePrivacySettings(
            @RequestBody PrivacySettingsDTO settings,
            Authentication authentication) {
        
        PrivacySettingsDTO updated = profileService.updatePrivacySettings(authentication.getName(), settings);
        return ResponseEntity.ok(ApiResponse.success("Privacy settings updated", updated));
    }
}
