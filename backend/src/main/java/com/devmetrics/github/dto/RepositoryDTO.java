package com.devmetrics.github.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepositoryDTO {
    
    private Long id;
    private Long githubRepoId;
    private String name;
    private String fullName;
    private String description;
    private String htmlUrl;
    private Boolean isPrivate;
    private Boolean isFork;
    private Boolean isTracked;
    private String primaryLanguage;
    private Integer starsCount;
    private Integer forksCount;
    private Integer openIssuesCount;
    private LocalDateTime lastSyncedAt;
    private LocalDateTime createdAtGithub;
    private LocalDateTime updatedAtGithub;
    private Map<String, Double> languages; // Language -> percentage
}
