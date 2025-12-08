package com.devmetrics.analytics.repository;

import com.devmetrics.analytics.entity.LanguageStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface LanguageStatsRepository extends JpaRepository<LanguageStats, Long> {

    List<LanguageStats> findByUserId(Long userId);

    List<LanguageStats> findByUserIdAndPeriodType(Long userId, LanguageStats.PeriodType periodType);

    Optional<LanguageStats> findByUserIdAndLanguageAndPeriodStartAndPeriodEnd(
        Long userId,
        String language,
        LocalDate periodStart,
        LocalDate periodEnd
    );

    @Query("SELECT ls FROM LanguageStats ls WHERE ls.user.id = :userId AND ls.periodType = :periodType AND ls.periodStart >= :startDate ORDER BY ls.totalBytes DESC")
    List<LanguageStats> findByUserIdAndPeriodTypeAndStartDateAfter(
        @Param("userId") Long userId,
        @Param("periodType") LanguageStats.PeriodType periodType,
        @Param("startDate") LocalDate startDate
    );

    @Query("SELECT ls FROM LanguageStats ls WHERE ls.user.id = :userId AND ls.periodStart BETWEEN :startDate AND :endDate ORDER BY ls.totalBytes DESC")
    List<LanguageStats> findByUserIdAndDateRange(
        @Param("userId") Long userId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    void deleteByUserIdAndPeriodStartBefore(Long userId, LocalDate beforeDate);
}
