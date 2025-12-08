package com.devmetrics.github.service;

import com.devmetrics.common.exception.NotFoundException;
import com.devmetrics.github.dto.RepositoryActivityDTO;
import com.devmetrics.github.dto.RepositoryComparisonDTO;
import com.devmetrics.github.dto.RepositoryInsightDTO;
import com.devmetrics.github.entity.Commit;
import com.devmetrics.github.entity.Issue;
import com.devmetrics.github.entity.PullRequest;
import com.devmetrics.github.entity.Repository;
import com.devmetrics.github.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Slf4j
public class RepositoryInsightService {

    private final RepositoryRepository repositoryRepository;
    private final CommitRepository commitRepository;
    private final PullRequestRepository pullRequestRepository;
    private final IssueRepository issueRepository;
    private final RepositoryLanguageRepository repositoryLanguageRepository;

    /**
     * Get activity summary for a repository
     */
    @Transactional(readOnly = true)
    public RepositoryActivityDTO getRepositoryActivity(Long repositoryId) {
        Repository repo = repositoryRepository.findById(repositoryId)
            .orElseThrow(() -> new NotFoundException("Repository not found"));

        List<Commit> allCommits = commitRepository.findByRepositoryId(repositoryId);
        List<PullRequest> allPRs = pullRequestRepository.findByRepositoryId(repositoryId);
        List<Issue> allIssues = issueRepository.findByRepositoryId(repositoryId);

        // Calculate metrics
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minus(30, ChronoUnit.DAYS);
        int commitsLast30Days = (int) allCommits.stream()
            .filter(c -> c.getCommitDate().isAfter(thirtyDaysAgo))
            .count();

        int totalAdditions = allCommits.stream()
            .mapToInt(c -> c.getAdditions() != null ? c.getAdditions() : 0)
            .sum();

        int totalDeletions = allCommits.stream()
            .mapToInt(c -> c.getDeletions() != null ? c.getDeletions() : 0)
            .sum();

        long openPRs = allPRs.stream()
            .filter(pr -> pr.getState() == PullRequest.PRState.OPEN)
            .count();

        long mergedPRs = allPRs.stream()
            .filter(PullRequest::getIsMerged)
            .count();

        long openIssues = allIssues.stream()
            .filter(issue -> issue.getState() == Issue.IssueState.OPEN)
            .count();

        long closedIssues = allIssues.stream()
            .filter(issue -> issue.getState() == Issue.IssueState.CLOSED)
            .count();

        LocalDateTime lastCommit = allCommits.stream()
            .map(Commit::getCommitDate)
            .max(LocalDateTime::compareTo)
            .orElse(null);

        LocalDateTime lastActivity = Stream.of(
                lastCommit,
                allPRs.stream().map(PullRequest::getCreatedAtGithub).max(LocalDateTime::compareTo).orElse(null),
                allIssues.stream().map(Issue::getCreatedAt).max(LocalDateTime::compareTo).orElse(null)
            )
            .filter(Objects::nonNull)
            .max(LocalDateTime::compareTo)
            .orElse(null);

        double activityScore = calculateActivityScore(commitsLast30Days, (int) openPRs, (int) openIssues);

        return RepositoryActivityDTO.builder()
            .repositoryId(repo.getId())
            .repositoryName(repo.getName())
            .fullName(repo.getFullName())
            .totalCommits(allCommits.size())
            .commitsLast30Days(commitsLast30Days)
            .totalPullRequests(allPRs.size())
            .openPullRequests((int) openPRs)
            .mergedPullRequests((int) mergedPRs)
            .totalIssues(allIssues.size())
            .openIssues((int) openIssues)
            .closedIssues((int) closedIssues)
            .totalAdditions(totalAdditions)
            .totalDeletions(totalDeletions)
            .primaryLanguage(repo.getPrimaryLanguage())
            .lastCommitDate(lastCommit)
            .lastActivityDate(lastActivity)
            .isTracked(repo.getIsTracked())
            .activityScore(activityScore)
            .build();
    }

    /**
     * Get comprehensive insights for a repository
     */
    @Transactional(readOnly = true)
    public RepositoryInsightDTO getRepositoryInsights(Long repositoryId) {
        Repository repo = repositoryRepository.findById(repositoryId)
            .orElseThrow(() -> new NotFoundException("Repository not found"));

        List<Commit> commits = commitRepository.findByRepositoryId(repositoryId);
        List<PullRequest> prs = pullRequestRepository.findByRepositoryId(repositoryId);
        List<Issue> issues = issueRepository.findByRepositoryId(repositoryId);

        // Commit insights
        double avgCommitsPerDay = calculateAvgCommitsPerDay(commits);
        int mostActiveDay = getMostActiveDay(commits);
        int mostActiveHour = getMostActiveHour(commits);

        // Contributor insights
        Map<String, Long> contributorCounts = commits.stream()
            .filter(c -> c.getAuthorGithubUsername() != null)
            .collect(Collectors.groupingBy(Commit::getAuthorGithubUsername, Collectors.counting()));

        String topContributor = contributorCounts.isEmpty() ? "N/A" :
            contributorCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");

        int topContributorCommits = contributorCounts.isEmpty() ? 0 :
            contributorCounts.values().stream().max(Long::compareTo).orElse(0L).intValue();

        // Code insights
        int totalLinesAdded = commits.stream()
            .mapToInt(c -> c.getAdditions() != null ? c.getAdditions() : 0).sum();
        int totalLinesDeleted = commits.stream()
            .mapToInt(c -> c.getDeletions() != null ? c.getDeletions() : 0).sum();
        double avgLinesPerCommit = commits.isEmpty() ? 0 : (totalLinesAdded + totalLinesDeleted) / (double) commits.size();

        // Language breakdown
        Map<String, Double> languageBreakdown = getLanguageBreakdown(repositoryId);

        // PR insights
        List<PullRequest> mergedPRs = prs.stream()
            .filter(pr -> pr.getIsMerged() && pr.getMergedAt() != null && pr.getCreatedAtGithub() != null)
            .collect(Collectors.toList());

        double avgPRMergeTime = mergedPRs.isEmpty() ? 0 :
            mergedPRs.stream()
                .mapToLong(pr -> Duration.between(pr.getCreatedAtGithub(), pr.getMergedAt()).toHours())
                .average()
                .orElse(0);

        long openPRs = prs.stream().filter(pr -> pr.getState() == PullRequest.PRState.OPEN).count();

        // Issue insights
        List<Issue> closedIssues = issues.stream()
            .filter(issue -> issue.getState() == Issue.IssueState.CLOSED && issue.getClosedAt() != null)
            .collect(Collectors.toList());

        double avgIssueCloseTime = closedIssues.isEmpty() ? 0 :
            closedIssues.stream()
                .mapToLong(issue -> Duration.between(issue.getCreatedAt(), issue.getClosedAt()).toHours())
                .average()
                .orElse(0);

        long openIssues = issues.stream().filter(issue -> issue.getState() == Issue.IssueState.OPEN).count();

        // Activity insights
        LocalDateTime firstCommit = commits.stream()
            .map(Commit::getCommitDate)
            .min(LocalDateTime::compareTo)
            .orElse(null);

        LocalDateTime lastCommit = commits.stream()
            .map(Commit::getCommitDate)
            .max(LocalDateTime::compareTo)
            .orElse(null);

        Integer daysSinceLastCommit = lastCommit != null ?
            (int) ChronoUnit.DAYS.between(lastCommit, LocalDateTime.now()) : null;

        boolean isActive = daysSinceLastCommit != null && daysSinceLastCommit <= 30;

        // Health score calculation
        double healthScore = calculateHealthScore(commits, prs, issues, daysSinceLastCommit);
        String healthStatus = getHealthStatus(healthScore);

        return RepositoryInsightDTO.builder()
            .repositoryId(repositoryId)
            .repositoryName(repo.getName())
            .totalCommits(commits.size())
            .avgCommitsPerDay(avgCommitsPerDay)
            .mostActiveDay(mostActiveDay)
            .mostActiveHour(mostActiveHour)
            .topContributor(topContributor)
            .topContributorCommits(topContributorCommits)
            .uniqueContributors(contributorCounts.size())
            .totalLinesAdded(totalLinesAdded)
            .totalLinesDeleted(totalLinesDeleted)
            .avgLinesPerCommit(avgLinesPerCommit)
            .languageBreakdown(languageBreakdown)
            .totalPRs(prs.size())
            .avgPRMergeTime(avgPRMergeTime)
            .openPRs((int) openPRs)
            .totalIssues(issues.size())
            .avgIssueCloseTime(avgIssueCloseTime)
            .openIssues((int) openIssues)
            .firstCommitDate(firstCommit)
            .lastCommitDate(lastCommit)
            .daysSinceLastCommit(daysSinceLastCommit)
            .isActive(isActive)
            .healthScore(healthScore)
            .healthStatus(healthStatus)
            .build();
    }

    /**
     * Compare two repositories
     */
    @Transactional(readOnly = true)
    public RepositoryComparisonDTO compareRepositories(Long repo1Id, Long repo2Id) {
        RepositoryActivityDTO activity1 = getRepositoryActivity(repo1Id);
        RepositoryActivityDTO activity2 = getRepositoryActivity(repo2Id);

        String moreActive = activity1.getActivityScore() > activity2.getActivityScore() ?
            activity1.getRepositoryName() : activity2.getRepositoryName();

        int commitDiff = activity1.getTotalCommits() - activity2.getTotalCommits();
        int prDiff = activity1.getTotalPullRequests() - activity2.getTotalPullRequests();
        int issueDiff = activity1.getTotalIssues() - activity2.getTotalIssues();

        String recommendation = generateComparisonRecommendation(activity1, activity2);

        return RepositoryComparisonDTO.builder()
            .repository1(activity1)
            .repository2(activity2)
            .moreActiveRepository(moreActive)
            .commitDifference(commitDiff)
            .prDifference(prDiff)
            .issueDifference(issueDiff)
            .recommendation(recommendation)
            .build();
    }

    // Helper methods

    private double calculateActivityScore(int commits30Days, int openPRs, int openIssues) {
        double score = 0;
        score += Math.min(commits30Days * 2, 50); // Max 50 points for commits
        score += Math.min(openPRs * 5, 30); // Max 30 points for PRs
        score += Math.min(openIssues * 2, 20); // Max 20 points for issues
        return Math.min(score, 100);
    }

    private double calculateAvgCommitsPerDay(List<Commit> commits) {
        if (commits.isEmpty()) return 0;

        LocalDateTime first = commits.stream()
            .map(Commit::getCommitDate)
            .min(LocalDateTime::compareTo)
            .orElse(LocalDateTime.now());

        LocalDateTime last = commits.stream()
            .map(Commit::getCommitDate)
            .max(LocalDateTime::compareTo)
            .orElse(LocalDateTime.now());

        long daysDiff = ChronoUnit.DAYS.between(first, last);
        return daysDiff > 0 ? commits.size() / (double) daysDiff : commits.size();
    }

    private int getMostActiveDay(List<Commit> commits) {
        if (commits.isEmpty()) return 1;

        Map<DayOfWeek, Long> dayCounts = commits.stream()
            .collect(Collectors.groupingBy(c -> c.getCommitDate().getDayOfWeek(), Collectors.counting()));

        return dayCounts.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(e -> e.getKey().getValue())
            .orElse(1);
    }

    private int getMostActiveHour(List<Commit> commits) {
        if (commits.isEmpty()) return 0;

        Map<Integer, Long> hourCounts = commits.stream()
            .collect(Collectors.groupingBy(c -> c.getCommitDate().getHour(), Collectors.counting()));

        return hourCounts.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse(0);
    }

    private Map<String, Double> getLanguageBreakdown(Long repositoryId) {
        return repositoryLanguageRepository.findByRepositoryId(repositoryId).stream()
            .collect(Collectors.toMap(
                lang -> lang.getLanguage(),
                lang -> lang.getPercentage()
            ));
    }

    private double calculateHealthScore(List<Commit> commits, List<PullRequest> prs, List<Issue> issues, Integer daysSinceLastCommit) {
        double score = 100.0;

        // Penalize for inactivity
        if (daysSinceLastCommit != null) {
            if (daysSinceLastCommit > 90) score -= 30;
            else if (daysSinceLastCommit > 30) score -= 15;
        }

        // Penalize for open issues
        long openIssues = issues.stream().filter(i -> i.getState() == Issue.IssueState.OPEN).count();
        score -= Math.min(openIssues * 2, 20);

        // Penalize for stale PRs
        long openPRs = prs.stream().filter(pr -> pr.getState() == PullRequest.PRState.OPEN).count();
        score -= Math.min(openPRs * 3, 15);

        // Bonus for recent activity
        if (daysSinceLastCommit != null && daysSinceLastCommit <= 7) score += 10;

        return Math.max(0, Math.min(score, 100));
    }

    private String getHealthStatus(double healthScore) {
        if (healthScore >= 80) return "Excellent";
        if (healthScore >= 60) return "Good";
        if (healthScore >= 40) return "Fair";
        if (healthScore >= 20) return "Poor";
        return "Inactive";
    }

    private String generateComparisonRecommendation(RepositoryActivityDTO repo1, RepositoryActivityDTO repo2) {
        StringBuilder rec = new StringBuilder();

        if (repo1.getActivityScore() > repo2.getActivityScore() + 20) {
            rec.append(repo1.getRepositoryName()).append(" is significantly more active. ");
        } else if (repo2.getActivityScore() > repo1.getActivityScore() + 20) {
            rec.append(repo2.getRepositoryName()).append(" is significantly more active. ");
        } else {
            rec.append("Both repositories have similar activity levels. ");
        }

        if (repo1.getCommitsLast30Days() > repo2.getCommitsLast30Days()) {
            rec.append(repo1.getRepositoryName()).append(" has more recent commits. ");
        } else if (repo2.getCommitsLast30Days() > repo1.getCommitsLast30Days()) {
            rec.append(repo2.getRepositoryName()).append(" has more recent commits. ");
        }

        return rec.toString();
    }
}
