package com.devmetrics.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsOverviewDTO {
    private Integer totalCommits;
    private Integer totalRepositories;
    private Integer totalAdditions;
    private Integer totalDeletions;
    private Integer totalPullRequests;
    private Integer totalIssues;
    private Integer currentStreak;
    private Integer longestStreak;
    private List<LanguageStatsDTO> topLanguages;
    private List<ActiveHourDTO> activeHours;
    private String mostProductiveDay; // e.g., "Monday"
}
