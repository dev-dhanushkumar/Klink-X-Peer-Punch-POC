package com.devmetrics.github.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepositoryInsightDTO {
    private Long repositoryId;
    private String repositoryName;
    
    // Commit insights
    private Integer totalCommits;
    private Double avgCommitsPerDay;
    private Integer mostActiveDay; // Day of week (1-7)
    private Integer mostActiveHour; // Hour (0-23)
    
    // Contribution insights
    private String topContributor;
    private Integer topContributorCommits;
    private Integer uniqueContributors;
    
    // Code insights
    private Integer totalLinesAdded;
    private Integer totalLinesDeleted;
    private Double avgLinesPerCommit;
    private Map<String, Double> languageBreakdown;
    
    // PR insights
    private Integer totalPRs;
    private Double avgPRMergeTime; // In hours
    private Integer openPRs;
    
    // Issue insights
    private Integer totalIssues;
    private Double avgIssueCloseTime; // In hours
    private Integer openIssues;
    
    // Activity insights
    private LocalDateTime firstCommitDate;
    private LocalDateTime lastCommitDate;
    private Integer daysSinceLastCommit;
    private Boolean isActive; // Activity in last 30 days
    
    // Health score
    private Double healthScore; // 0-100
    private String healthStatus; // "Excellent", "Good", "Fair", "Poor", "Inactive"
}
