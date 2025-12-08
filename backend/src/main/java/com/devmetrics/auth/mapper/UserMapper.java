package com.devmetrics.auth.mapper;

import com.devmetrics.auth.dto.UserDTO;
import com.devmetrics.auth.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserDTO toDTO(User user) {
        if (user == null) {
            return null;
        }

        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .githubUsername(user.getGithubUsername())
                .avatarUrl(user.getAvatarUrl())
                .bio(user.getBio())
                .location(user.getLocation())
                .company(user.getCompany())
                .websiteUrl(user.getWebsiteUrl())
                .emailVerified(user.getEmailVerified())
                .profileVisibility(user.getProfileVisibility())
                .lastLoginAt(user.getLastLoginAt())
                .lastGithubSyncAt(user.getLastGithubSyncAt())
                .createdAt(user.getCreatedAt())
                .build();
    }

    public User toEntity(UserDTO dto) {
        if (dto == null) {
            return null;
        }

        User user = User.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .githubUsername(dto.getGithubUsername())
                .avatarUrl(dto.getAvatarUrl())
                .bio(dto.getBio())
                .location(dto.getLocation())
                .company(dto.getCompany())
                .websiteUrl(dto.getWebsiteUrl())
                .emailVerified(dto.getEmailVerified())
                .lastLoginAt(dto.getLastLoginAt())
                .lastGithubSyncAt(dto.getLastGithubSyncAt())
                .build();
        
        // Note: ID cannot be set via builder as it's managed by JPA
        return user;
    }
}
