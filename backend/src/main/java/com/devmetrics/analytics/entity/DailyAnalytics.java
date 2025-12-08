package com.devmetrics.analytics.entity;

import com.devmetrics.auth.entity.User;
import com.devmetrics.common.entity.BaseEntity;
import com.devmetrics.github.entity.Repository;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "daily_analytics", indexes = {
    @Index(name = "idx_user_date", columnList = "user_id, analytics_date"),
    @Index(name = "idx_repo_date", columnList = "repository_id, analytics_date"),
    @Index(name = "idx_date", columnList = "analytics_date")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyAnalytics extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repository_id")
    private Repository repository;

    @Column(name = "analytics_date", nullable = false)
    private LocalDate analyticsDate;

    @Column(name = "commits_count")
    private Integer commitsCount = 0;

    @Column(name = "additions")
    private Integer additions = 0;

    @Column(name = "deletions")
    private Integer deletions = 0;

    @Column(name = "total_changes")
    private Integer totalChanges = 0;

    @Column(name = "files_changed")
    private Integer filesChanged = 0;

    @Column(name = "prs_created")
    private Integer prsCreated = 0;

    @Column(name = "prs_merged")
    private Integer prsMerged = 0;

    @Column(name = "prs_closed")
    private Integer prsClosed = 0;

    @Column(name = "issues_created")
    private Integer issuesCreated = 0;

    @Column(name = "issues_closed")
    private Integer issuesClosed = 0;

    @Column(name = "reviews_given")
    private Integer reviewsGiven = 0;

    @Column(name = "comments_made")
    private Integer commentsMade = 0;

    @Column(name = "active_hours")
    private Double activeHours = 0.0;

    @Column(name = "productivity_score")
    private Double productivityScore = 0.0;

    @PrePersist
    @PreUpdate
    protected void calculateMetrics() {
        if (additions != null && deletions != null) {
            totalChanges = additions + deletions;
        }
        // Calculate productivity score based on various metrics
        calculateProductivityScore();
    }

    private void calculateProductivityScore() {
        // Simple scoring algorithm (can be enhanced)
        double score = 0.0;
        score += (commitsCount != null ? commitsCount * 10 : 0);
        score += (prsCreated != null ? prsCreated * 20 : 0);
        score += (prsMerged != null ? prsMerged * 30 : 0);
        score += (issuesClosed != null ? issuesClosed * 15 : 0);
        score += (reviewsGiven != null ? reviewsGiven * 25 : 0);
        score += (totalChanges != null ? Math.min(totalChanges / 100.0, 50) : 0);
        
        this.productivityScore = Math.min(score, 100.0); // Cap at 100
    }
}
