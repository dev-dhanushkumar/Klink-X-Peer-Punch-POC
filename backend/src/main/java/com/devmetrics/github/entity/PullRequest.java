package com.devmetrics.github.entity;

import com.devmetrics.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "pull_requests", indexes = {
    @Index(name = "idx_repo_pr", columnList = "repository_id"),
    @Index(name = "idx_pr_number", columnList = "repository_id, pr_number"),
    @Index(name = "idx_pr_state", columnList = "state"),
    @Index(name = "idx_pr_author", columnList = "author_username")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PullRequest extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repository_id", nullable = false)
    private Repository repository;

    @Column(name = "pr_number", nullable = false)
    private Integer prNumber;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private PRState state;

    @Column(name = "author_username")
    private String authorUsername;

    @Column(name = "author_avatar_url")
    private String authorAvatarUrl;

    @Column(name = "html_url")
    private String htmlUrl;

    @Column(name = "head_branch")
    private String headBranch;

    @Column(name = "base_branch")
    private String baseBranch;

    @Column(name = "is_merged")
    private Boolean isMerged = false;

    @Column(name = "merged_at")
    private LocalDateTime mergedAt;

    @Column(name = "merged_by_username")
    private String mergedByUsername;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @Column(name = "additions")
    private Integer additions = 0;

    @Column(name = "deletions")
    private Integer deletions = 0;

    @Column(name = "changed_files")
    private Integer changedFiles = 0;

    @Column(name = "comments_count")
    private Integer commentsCount = 0;

    @Column(name = "review_comments_count")
    private Integer reviewCommentsCount = 0;

    @Column(name = "commits_count")
    private Integer commitsCount = 0;

    @Column(name = "created_at_github")
    private LocalDateTime createdAtGithub;

    @Column(name = "updated_at_github")
    private LocalDateTime updatedAtGithub;

    public enum PRState {
        OPEN, CLOSED, MERGED
    }
}
