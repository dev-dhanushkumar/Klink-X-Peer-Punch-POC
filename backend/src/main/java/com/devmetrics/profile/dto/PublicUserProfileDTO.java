package com.devmetrics.profile.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublicUserProfileDTO {

    private Long id;
    private String username;
    private String githubUsername;
    private String avatarUrl;
    private String bio;
    
    // These fields respect privacy settings
    private String email;
    private String location;
    private String company;
    private String websiteUrl;
    
    private LocalDateTime lastGithubSyncAt;
    private LocalDateTime joinedAt;
}
