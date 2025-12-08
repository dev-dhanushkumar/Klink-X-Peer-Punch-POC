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
public class RepositoryActivityDTO {
    private Long repositoryId;
    private String repositoryName;
    private String fullName;
    private Integer totalCommits;
    private Integer commitsLast30Days;
    private Integer totalPullRequests;
    private Integer openPullRequests;
    private Integer mergedPullRequests;
    private Integer totalIssues;
    private Integer openIssues;
    private Integer closedIssues;
    private Integer totalAdditions;
    private Integer totalDeletions;
    private String primaryLanguage;
    private LocalDateTime lastCommitDate;
    private LocalDateTime lastActivityDate;
    private Boolean isTracked;
    private Double activityScore; // 0-100
}
