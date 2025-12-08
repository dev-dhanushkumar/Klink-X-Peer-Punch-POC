package com.devmetrics.auth.entity;

import com.devmetrics.common.entity.BaseEntity;
import com.devmetrics.github.entity.Repository;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users", indexes = {
    @Index(name = "idx_email", columnList = "email"),
    @Index(name = "idx_github_id", columnList = "github_id"),
    @Index(name = "idx_username", columnList = "username")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "github_id", unique = true)
    private String githubId;

    @Column(name = "github_username")
    private String githubUsername;

    @Column(name = "github_access_token")
    private String githubAccessToken;

    @Column(name = "github_refresh_token")
    private String githubRefreshToken;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;

    @Column(name = "location")
    private String location;

    @Column(name = "company")
    private String company;

    @Column(name = "website_url")
    private String websiteUrl;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Column(name = "last_github_sync_at")
    private LocalDateTime lastGithubSyncAt;

    @Column(name = "email_verified")
    private Boolean emailVerified = false;

    @Column(name = "profile_visibility", length = 20)
    @Enumerated(EnumType.STRING)
    private ProfileVisibility profileVisibility = ProfileVisibility.PUBLIC;

    @Column(name = "show_email_publicly")
    private Boolean showEmailPublicly = false;

    @Column(name = "show_location_publicly")
    private Boolean showLocationPublicly = true;

    @Column(name = "show_company_publicly")
    private Boolean showCompanyPublicly = true;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Repository> repositories = new HashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<UserPreference> preferences = new HashSet<>();

    public enum ProfileVisibility {
        PUBLIC,    // Anyone can view profile and analytics
        PRIVATE,   // Only the user can view their data
        UNLISTED   // Only people with direct link can view
    }

    @PrePersist
    protected void onCreate() {
        if (isActive == null) {
            isActive = true;
        }
        if (emailVerified == null) {
            emailVerified = false;
        }
        if (profileVisibility == null) {
            profileVisibility = ProfileVisibility.PUBLIC;
        }
        if (showEmailPublicly == null) {
            showEmailPublicly = false;
        }
        if (showLocationPublicly == null) {
            showLocationPublicly = true;
        }
        if (showCompanyPublicly == null) {
            showCompanyPublicly = true;
        }
    }
}
