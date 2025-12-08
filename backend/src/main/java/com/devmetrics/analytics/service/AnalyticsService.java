package com.devmetrics.analytics.service;

import com.devmetrics.analytics.dto.ActiveHourDTO;
import com.devmetrics.analytics.dto.AnalyticsOverviewDTO;
import com.devmetrics.analytics.dto.ContributionHeatmapDTO;
import com.devmetrics.analytics.dto.LanguageStatsDTO;
import com.devmetrics.analytics.entity.DailyAnalytics;
import com.devmetrics.analytics.repository.DailyAnalyticsRepository;
import com.devmetrics.analytics.repository.LanguageStatsRepository;
import com.devmetrics.auth.entity.User;
import com.devmetrics.auth.repository.UserRepository;
import com.devmetrics.common.exception.NotFoundException;
import com.devmetrics.github.entity.Commit;
import com.devmetrics.github.entity.Repository;
import com.devmetrics.github.repository.CommitRepository;
import com.devmetrics.github.repository.RepositoryRepository;
import com.devmetrics.github.repository.RepositoryLanguageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {

    private final UserRepository userRepository;
    private final CommitRepository commitRepository;
    private final RepositoryRepository repositoryRepository;
    private final RepositoryLanguageRepository repositoryLanguageRepository;
    private final DailyAnalyticsRepository dailyAnalyticsRepository;
    private final LanguageStatsRepository languageStatsRepository;

    /**
     * Get complete analytics overview for a user
     */
    @Transactional(readOnly = true)
    public AnalyticsOverviewDTO getAnalyticsOverview(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new NotFoundException("User not found"));

        List<Repository> repos = repositoryRepository.findByUserId(user.getId());
        List<Commit> allCommits = repos.stream()
            .flatMap(repo -> commitRepository.findByRepositoryId(repo.getId()).stream())
            .collect(Collectors.toList());

        // Calculate totals
        int totalCommits = allCommits.size();
        int totalAdditions = allCommits.stream()
            .mapToInt(c -> c.getAdditions() != null ? c.getAdditions() : 0)
            .sum();
        int totalDeletions = allCommits.stream()
            .mapToInt(c -> c.getDeletions() != null ? c.getDeletions() : 0)
            .sum();

        // Get top languages
        List<LanguageStatsDTO> topLanguages = getLanguageStats(user.getId())
            .stream()
            .limit(5)
            .collect(Collectors.toList());

        // Get active hours
        List<ActiveHourDTO> activeHours = getActiveHours(allCommits);

        // Calculate streaks
        Map<String, Integer> streaks = calculateStreaks(allCommits);

        // Most productive day
        String mostProductiveDay = getMostProductiveDay(allCommits);

        return AnalyticsOverviewDTO.builder()
            .totalCommits(totalCommits)
            .totalRepositories(repos.size())
            .totalAdditions(totalAdditions)
            .totalDeletions(totalDeletions)
            .totalPullRequests(0) // TODO: Add PR count
            .totalIssues(0) // TODO: Add issue count
            .currentStreak(streaks.get("current"))
            .longestStreak(streaks.get("longest"))
            .topLanguages(topLanguages)
            .activeHours(activeHours)
            .mostProductiveDay(mostProductiveDay)
            .build();
    }

    /**
     * Get contribution heatmap data for the last year
     */
    @Transactional(readOnly = true)
    public List<ContributionHeatmapDTO> getContributionHeatmap(String username, int days) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new NotFoundException("User not found"));

        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);

        List<DailyAnalytics> analytics = dailyAnalyticsRepository
            .findByUserIdAndAnalyticsDateBetween(user.getId(), startDate, endDate);

        // Create map of date -> analytics
        Map<LocalDate, DailyAnalytics> analyticsMap = analytics.stream()
            .collect(Collectors.toMap(DailyAnalytics::getAnalyticsDate, a -> a));

        // Fill in all dates (including days with 0 commits)
        List<ContributionHeatmapDTO> heatmap = new ArrayList<>();
        LocalDate current = startDate;
        
        while (!current.isAfter(endDate)) {
            DailyAnalytics dayAnalytics = analyticsMap.get(current);
            int commits = dayAnalytics != null ? dayAnalytics.getCommitsCount() : 0;
            int additions = dayAnalytics != null ? dayAnalytics.getAdditions() : 0;
            int deletions = dayAnalytics != null ? dayAnalytics.getDeletions() : 0;
            
            heatmap.add(ContributionHeatmapDTO.builder()
                .date(current)
                .commits(commits)
                .additions(additions)
                .deletions(deletions)
                .level(calculateHeatmapLevel(commits))
                .build());
            
            current = current.plusDays(1);
        }

        return heatmap;
    }

    /**
     * Get language statistics for a user
     */
    @Transactional(readOnly = true)
    public List<LanguageStatsDTO> getLanguageStats(Long userId) {
        List<Repository> repos = repositoryRepository.findByUserId(userId);
        
        // Aggregate language bytes across all repositories
        Map<String, Long> languageBytes = new HashMap<>();
        Map<String, Integer> languageRepoCount = new HashMap<>();
        
        for (Repository repo : repos) {
            repositoryLanguageRepository.findByRepositoryId(repo.getId())
                .forEach(lang -> {
                    String language = lang.getLanguage();
                    languageBytes.merge(language, lang.getBytesCount(), Long::sum);
                    languageRepoCount.merge(language, 1, Integer::sum);
                });
        }
        
        long totalBytes = languageBytes.values().stream().mapToLong(Long::longValue).sum();
        
        return languageBytes.entrySet().stream()
            .map(entry -> LanguageStatsDTO.builder()
                .language(entry.getKey())
                .bytesCount(entry.getValue())
                .percentage(totalBytes > 0 ? (entry.getValue() * 100.0 / totalBytes) : 0.0)
                .repositoryCount(languageRepoCount.get(entry.getKey()))
                .build())
            .sorted(Comparator.comparing(LanguageStatsDTO::getBytesCount).reversed())
            .collect(Collectors.toList());
    }

    /**
     * Calculate active coding hours (0-23)
     */
    private List<ActiveHourDTO> getActiveHours(List<Commit> commits) {
        Map<Integer, Long> hourCounts = commits.stream()
            .filter(c -> c.getCommitDate() != null)
            .collect(Collectors.groupingBy(
                c -> c.getCommitDate().getHour(),
                Collectors.counting()
            ));

        long totalCommits = commits.size();

        return hourCounts.entrySet().stream()
            .map(entry -> ActiveHourDTO.builder()
                .hour(entry.getKey())
                .commitCount(entry.getValue().intValue())
                .percentage(totalCommits > 0 ? (entry.getValue() * 100.0 / totalCommits) : 0.0)
                .build())
            .sorted(Comparator.comparing(ActiveHourDTO::getCommitCount).reversed())
            .collect(Collectors.toList());
    }

    /**
     * Calculate current and longest streak
     */
    private Map<String, Integer> calculateStreaks(List<Commit> commits) {
        if (commits.isEmpty()) {
            return Map.of("current", 0, "longest", 0);
        }

        Set<LocalDate> commitDates = commits.stream()
            .map(c -> c.getCommitDate().toLocalDate())
            .collect(Collectors.toSet());

        int currentStreak = 0;
        int longestStreak = 0;
        int tempStreak = 0;

        LocalDate today = LocalDate.now();
        LocalDate checkDate = today;

        // Calculate current streak
        while (commitDates.contains(checkDate)) {
            currentStreak++;
            checkDate = checkDate.minusDays(1);
        }

        // Calculate longest streak
        List<LocalDate> sortedDates = commitDates.stream()
            .sorted()
            .collect(Collectors.toList());

        for (int i = 0; i < sortedDates.size(); i++) {
            if (i == 0 || sortedDates.get(i).equals(sortedDates.get(i - 1).plusDays(1))) {
                tempStreak++;
                longestStreak = Math.max(longestStreak, tempStreak);
            } else {
                tempStreak = 1;
            }
        }

        return Map.of("current", currentStreak, "longest", longestStreak);
    }

    /**
     * Find most productive day of the week
     */
    private String getMostProductiveDay(List<Commit> commits) {
        if (commits.isEmpty()) {
            return "N/A";
        }

        Map<DayOfWeek, Long> dayCounts = commits.stream()
            .collect(Collectors.groupingBy(
                c -> c.getCommitDate().getDayOfWeek(),
                Collectors.counting()
            ));

        return dayCounts.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(entry -> entry.getKey().toString())
            .orElse("N/A");
    }

    /**
     * Calculate heatmap intensity level (0-4)
     */
    private int calculateHeatmapLevel(int commits) {
        if (commits == 0) return 0;
        if (commits <= 2) return 1;
        if (commits <= 5) return 2;
        if (commits <= 10) return 3;
        return 4;
    }

    /**
     * Calculate and cache daily analytics for a user
     */
    @Transactional
    public void calculateDailyAnalytics(Long userId, LocalDate date) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new NotFoundException("User not found"));

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

        List<Repository> repos = repositoryRepository.findByUserId(userId);
        List<Commit> dayCommits = new ArrayList<>();

        for (Repository repo : repos) {
            List<Commit> repoCommits = commitRepository.findByRepositoryIdAndDateRange(
                repo.getId(), startOfDay, endOfDay);
            dayCommits.addAll(repoCommits);
        }

        if (dayCommits.isEmpty() && dailyAnalyticsRepository
                .findByUserIdAndAnalyticsDate(userId, date).isEmpty()) {
            return; // No data and no existing record
        }

        DailyAnalytics analytics = dailyAnalyticsRepository
            .findByUserIdAndAnalyticsDate(userId, date)
            .orElse(DailyAnalytics.builder()
                .user(user)
                .analyticsDate(date)
                .build());

        analytics.setCommitsCount(dayCommits.size());
        analytics.setAdditions(dayCommits.stream()
            .mapToInt(c -> c.getAdditions() != null ? c.getAdditions() : 0).sum());
        analytics.setDeletions(dayCommits.stream()
            .mapToInt(c -> c.getDeletions() != null ? c.getDeletions() : 0).sum());
        analytics.setFilesChanged(dayCommits.stream()
            .mapToInt(c -> c.getFilesChanged() != null ? c.getFilesChanged() : 0).sum());

        dailyAnalyticsRepository.save(analytics);
        
        log.info("Calculated daily analytics for user {} on {}: {} commits",
            userId, date, dayCommits.size());
    }

    /**
     * Recalculate analytics for last N days
     */
    @Transactional
    public void recalculateAnalytics(String username, int days) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new NotFoundException("User not found"));

        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);

        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            calculateDailyAnalytics(user.getId(), current);
            current = current.plusDays(1);
        }

        log.info("Recalculated analytics for user {} for last {} days", username, days);
    }
}
