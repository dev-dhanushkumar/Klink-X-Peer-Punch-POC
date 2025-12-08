package com.devmetrics.analytics.repository;

import com.devmetrics.analytics.entity.DailyAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailyAnalyticsRepository extends JpaRepository<DailyAnalytics, Long> {

    Optional<DailyAnalytics> findByUserIdAndAnalyticsDate(Long userId, LocalDate date);

    Optional<DailyAnalytics> findByUserIdAndRepositoryIdAndAnalyticsDate(Long userId, Long repositoryId, LocalDate date);

    List<DailyAnalytics> findByUserIdAndAnalyticsDateBetween(Long userId, LocalDate startDate, LocalDate endDate);

    List<DailyAnalytics> findByUserIdAndRepositoryIdAndAnalyticsDateBetween(
        Long userId, 
        Long repositoryId, 
        LocalDate startDate, 
        LocalDate endDate
    );

    @Query("SELECT da FROM DailyAnalytics da WHERE da.user.id = :userId AND da.repository IS NULL AND da.analyticsDate BETWEEN :startDate AND :endDate")
    List<DailyAnalytics> findUserDailyAnalytics(
        @Param("userId") Long userId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    @Query("SELECT SUM(da.commitsCount) FROM DailyAnalytics da WHERE da.user.id = :userId AND da.analyticsDate BETWEEN :startDate AND :endDate")
    Long sumCommitsByUserIdAndDateRange(@Param("userId") Long userId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(da.additions) FROM DailyAnalytics da WHERE da.user.id = :userId AND da.analyticsDate BETWEEN :startDate AND :endDate")
    Long sumAdditionsByUserIdAndDateRange(@Param("userId") Long userId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(da.deletions) FROM DailyAnalytics da WHERE da.user.id = :userId AND da.analyticsDate BETWEEN :startDate AND :endDate")
    Long sumDeletionsByUserIdAndDateRange(@Param("userId") Long userId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT AVG(da.productivityScore) FROM DailyAnalytics da WHERE da.user.id = :userId AND da.analyticsDate BETWEEN :startDate AND :endDate")
    Double avgProductivityScoreByUserIdAndDateRange(@Param("userId") Long userId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
