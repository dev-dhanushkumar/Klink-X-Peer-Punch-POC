package com.devmetrics.github.entity;

import com.devmetrics.auth.entity.User;
import com.devmetrics.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "repositories", indexes = {
    @Index(name = "idx_user_repo", columnList = "user_id"),
    @Index(name = "idx_github_repo_id", columnList = "github_repo_id"),
    @Index(name = "idx_repo_name", columnList = "name")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Repository extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "github_repo_id", unique = true, nullable = false)
    private Long githubRepoId;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(name = "full_name", nullable = false, length = 255)
    private String fullName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "html_url", nullable = false)
    private String htmlUrl;

    @Column(name = "clone_url")
    private String cloneUrl;

    @Column(name = "owner_login", nullable = false)
    private String ownerLogin;

    @Column(name = "owner_avatar_url")
    private String ownerAvatarUrl;

    @Column(name = "is_private")
    private Boolean isPrivate = false;

    @Column(name = "is_fork")
    private Boolean isFork = false;

    @Column(name = "is_tracked")
    private Boolean isTracked = true;

    @Column(name = "primary_language")
    private String primaryLanguage;

    @Column(name = "stars_count")
    private Integer starsCount = 0;

    @Column(name = "forks_count")
    private Integer forksCount = 0;

    @Column(name = "open_issues_count")
    private Integer openIssuesCount = 0;

    @Column(name = "watchers_count")
    private Integer watchersCount = 0;

    @Column(name = "size_kb")
    private Long sizeKb = 0L;

    @Column(name = "default_branch")
    private String defaultBranch = "main";

    @Column(name = "last_synced_at")
    private LocalDateTime lastSyncedAt;

    @Column(name = "created_at_github")
    private LocalDateTime createdAtGithub;

    @Column(name = "updated_at_github")
    private LocalDateTime updatedAtGithub;

    @Column(name = "pushed_at_github")
    private LocalDateTime pushedAtGithub;

    @OneToMany(mappedBy = "repository", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Commit> commits = new HashSet<>();

    @OneToMany(mappedBy = "repository", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<PullRequest> pullRequests = new HashSet<>();

    @OneToMany(mappedBy = "repository", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Issue> issues = new HashSet<>();

    @OneToMany(mappedBy = "repository", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<RepositoryLanguage> languages = new HashSet<>();
}
