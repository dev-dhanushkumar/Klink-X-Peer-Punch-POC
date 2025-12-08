package com.devmetrics.analytics.entity;

import com.devmetrics.auth.entity.User;
import com.devmetrics.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "language_stats", indexes = {
    @Index(name = "idx_user_lang_date", columnList = "user_id, language, period_start"),
    @Index(name = "idx_period", columnList = "period_start, period_end")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LanguageStats extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 50)
    private String language;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Column(name = "period_type", length = 20)
    @Enumerated(EnumType.STRING)
    private PeriodType periodType;

    @Column(name = "total_bytes")
    private Long totalBytes = 0L;

    @Column(name = "commits_count")
    private Integer commitsCount = 0;

    @Column(name = "repositories_count")
    private Integer repositoriesCount = 0;

    @Column(name = "additions")
    private Integer additions = 0;

    @Column(name = "deletions")
    private Integer deletions = 0;

    @Column(name = "percentage")
    private Double percentage = 0.0;

    public enum PeriodType {
        DAILY, WEEKLY, MONTHLY, YEARLY
    }
}
