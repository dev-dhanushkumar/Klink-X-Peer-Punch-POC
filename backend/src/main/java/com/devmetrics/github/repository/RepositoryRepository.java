package com.devmetrics.github.repository;

import com.devmetrics.github.entity.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@org.springframework.stereotype.Repository
public interface RepositoryRepository extends JpaRepository<Repository, Long> {

    List<Repository> findByUserId(Long userId);

    List<Repository> findByUserIdAndIsTracked(Long userId, Boolean isTracked);

    Optional<Repository> findByGithubRepoId(Long githubRepoId);

    Optional<Repository> findByUserIdAndGithubRepoId(Long userId, Long githubRepoId);

    boolean existsByGithubRepoId(Long githubRepoId);

    @Query("SELECT r FROM Repository r WHERE r.user.id = :userId AND r.isDeleted = false ORDER BY r.updatedAtGithub DESC")
    List<Repository> findActiveByUserId(@Param("userId") Long userId);

    @Query("SELECT r FROM Repository r WHERE r.user.id = :userId AND r.isTracked = true AND r.isDeleted = false")
    List<Repository> findTrackedByUserId(@Param("userId") Long userId);

    @Query("SELECT r FROM Repository r WHERE r.isTracked = true AND (r.lastSyncedAt IS NULL OR r.lastSyncedAt < :beforeDate)")
    List<Repository> findRepositoriesNeedingSync(@Param("beforeDate") LocalDateTime beforeDate);

    @Query("SELECT r FROM Repository r WHERE r.user.id = :userId AND r.primaryLanguage = :language")
    List<Repository> findByUserIdAndLanguage(@Param("userId") Long userId, @Param("language") String language);

    @Query("SELECT COUNT(r) FROM Repository r WHERE r.user.id = :userId AND r.isTracked = true")
    Long countTrackedByUserId(@Param("userId") Long userId);
}
