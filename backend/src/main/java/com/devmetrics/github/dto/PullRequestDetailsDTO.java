package com.devmetrics.github.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PullRequestDetailsDTO {
    private Integer prNumber;
    private String title;
    private String description; // Fetched on-demand from GitHub
    private String state;
    private String authorUsername;
    private String authorAvatarUrl;
    private String htmlUrl;
    private String headBranch;
    private String baseBranch;
    private Boolean isMerged;
    private LocalDateTime mergedAt;
    private String mergedByUsername;
    private LocalDateTime closedAt;
    private Integer additions;
    private Integer deletions;
    private Integer changedFiles;
    private Integer commentsCount;
    private Integer reviewCommentsCount;
    private Integer commitsCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
