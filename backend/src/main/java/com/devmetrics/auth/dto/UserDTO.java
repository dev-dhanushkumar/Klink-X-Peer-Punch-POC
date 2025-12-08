package com.devmetrics.auth.dto;

import com.devmetrics.auth.entity.User.ProfileVisibility;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    private Long id;
    private String username;
    private String email;
    private String githubUsername;
    private String avatarUrl;
    private String bio;
    private String location;
    private String company;
    private String websiteUrl;
    private Boolean emailVerified;
    private ProfileVisibility profileVisibility;
    private LocalDateTime lastLoginAt;
    private LocalDateTime lastGithubSyncAt;
    private LocalDateTime createdAt;
}
