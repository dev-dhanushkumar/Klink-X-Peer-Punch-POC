package com.devmetrics.github.entity;

import com.devmetrics.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "commits", indexes = {
    @Index(name = "idx_repo_commit", columnList = "repository_id"),
    @Index(name = "idx_commit_sha", columnList = "sha"),
    @Index(name = "idx_commit_date", columnList = "commit_date"),
    @Index(name = "idx_author_email", columnList = "author_email")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Commit extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repository_id", nullable = false)
    private Repository repository;

    @Column(nullable = false, unique = true, length = 40)
    private String sha;

    @Column(name = "message", columnDefinition = "TEXT")
    private String message;

    @Column(name = "author_name")
    private String authorName;

    @Column(name = "author_email")
    private String authorEmail;

    @Column(name = "author_github_username")
    private String authorGithubUsername;

    @Column(name = "committer_name")
    private String committerName;

    @Column(name = "committer_email")
    private String committerEmail;

    @Column(name = "commit_date", nullable = false)
    private LocalDateTime commitDate;

    @Column(name = "additions")
    private Integer additions = 0;

    @Column(name = "deletions")
    private Integer deletions = 0;

    @Column(name = "total_changes")
    private Integer totalChanges = 0;

    @Column(name = "files_changed")
    private Integer filesChanged = 0;

    @Column(name = "branch_name")
    private String branchName;

    @Column(name = "is_merge_commit")
    private Boolean isMergeCommit = false;

    @Column(name = "parent_shas", columnDefinition = "TEXT")
    private String parentShas; // Comma-separated

    @PrePersist
    @PreUpdate
    protected void calculateTotalChanges() {
        if (additions != null && deletions != null) {
            totalChanges = additions + deletions;
        }
    }
}
