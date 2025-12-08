package com.devmetrics.profile.service;

import com.devmetrics.auth.entity.User;
import com.devmetrics.auth.entity.User.ProfileVisibility;
import com.devmetrics.auth.repository.UserRepository;
import com.devmetrics.common.exception.ResourceNotFoundException;
import com.devmetrics.common.exception.UnauthorizedException;
import com.devmetrics.profile.dto.PrivacySettingsDTO;
import com.devmetrics.profile.dto.PublicUserProfileDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProfileService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public PublicUserProfileDTO getPublicProfile(String username, String requestingUsername) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        // Check if profile is accessible
        boolean isOwner = requestingUsername != null && requestingUsername.equals(username);
        
        if (user.getProfileVisibility() == ProfileVisibility.PRIVATE && !isOwner) {
            throw new UnauthorizedException("This profile is private");
        }

        return buildPublicProfile(user, isOwner);
    }

    private PublicUserProfileDTO buildPublicProfile(User user, boolean isOwner) {
        PublicUserProfileDTO.PublicUserProfileDTOBuilder builder = PublicUserProfileDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .githubUsername(user.getGithubUsername())
                .avatarUrl(user.getAvatarUrl())
                .bio(user.getBio())
                .websiteUrl(user.getWebsiteUrl())
                .lastGithubSyncAt(user.getLastGithubSyncAt())
                .joinedAt(user.getCreatedAt());

        // Include private fields if owner or if user allows public display
        if (isOwner || user.getShowEmailPublicly()) {
            builder.email(user.getEmail());
        }

        if (isOwner || user.getShowLocationPublicly()) {
            builder.location(user.getLocation());
        }

        if (isOwner || user.getShowCompanyPublicly()) {
            builder.company(user.getCompany());
        }

        return builder.build();
    }

    @Transactional(readOnly = true)
    public PrivacySettingsDTO getPrivacySettings(String username) {
        User user = userRepository.findActiveByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return PrivacySettingsDTO.builder()
                .profileVisibility(user.getProfileVisibility())
                .showEmailPublicly(user.getShowEmailPublicly())
                .showLocationPublicly(user.getShowLocationPublicly())
                .showCompanyPublicly(user.getShowCompanyPublicly())
                .build();
    }

    @Transactional
    public PrivacySettingsDTO updatePrivacySettings(String username, PrivacySettingsDTO settings) {
        User user = userRepository.findActiveByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (settings.getProfileVisibility() != null) {
            user.setProfileVisibility(settings.getProfileVisibility());
        }

        if (settings.getShowEmailPublicly() != null) {
            user.setShowEmailPublicly(settings.getShowEmailPublicly());
        }

        if (settings.getShowLocationPublicly() != null) {
            user.setShowLocationPublicly(settings.getShowLocationPublicly());
        }

        if (settings.getShowCompanyPublicly() != null) {
            user.setShowCompanyPublicly(settings.getShowCompanyPublicly());
        }

        userRepository.save(user);
        log.info("Privacy settings updated for user: {}", username);

        return getPrivacySettings(username);
    }
}
