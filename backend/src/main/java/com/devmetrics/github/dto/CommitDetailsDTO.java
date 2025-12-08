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
public class CommitDetailsDTO {
    private String sha;
    private String message;
    private String authorName;
    private String authorEmail;
    private String authorGithubUsername;
    private String committerName;
    private String committerEmail;
    private LocalDateTime commitDate;
    private Integer additions;
    private Integer deletions;
    private Integer totalChanges;
    private Integer filesChanged;
    private String htmlUrl;
}
