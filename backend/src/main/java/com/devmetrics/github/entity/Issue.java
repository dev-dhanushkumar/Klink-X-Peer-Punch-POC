package com.devmetrics.github.entity;

import com.devmetrics.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "issues", indexes = {
    @Index(name = "idx_repo_issue", columnList = "repository_id"),
    @Index(name = "idx_issue_number", columnList = "repository_id, issue_number"),
    @Index(name = "idx_issue_state", columnList = "state"),
    @Index(name = "idx_issue_author", columnList = "author_username")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Issue extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repository_id", nullable = false)
    private Repository repository;

    @Column(name = "issue_number", nullable = false)
    private Integer issueNumber;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String body;

    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private IssueState state;

    @Column(name = "author_username")
    private String authorUsername;

    @Column(name = "author_avatar_url")
    private String authorAvatarUrl;

    @Column(name = "html_url")
    private String htmlUrl;

    @Column(name = "labels", columnDefinition = "TEXT")
    private String labels; // Comma-separated

    @Column(name = "assignees", columnDefinition = "TEXT")
    private String assignees; // Comma-separated usernames

    @Column(name = "comments_count")
    private Integer commentsCount = 0;

    @Column(name = "is_pull_request")
    private Boolean isPullRequest = false;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @Column(name = "closed_by_username")
    private String closedByUsername;

    @Column(name = "created_at_github")
    private LocalDateTime createdAtGithub;

    @Column(name = "updated_at_github")
    private LocalDateTime updatedAtGithub;

    public enum IssueState {
        OPEN, CLOSED
    }
}
