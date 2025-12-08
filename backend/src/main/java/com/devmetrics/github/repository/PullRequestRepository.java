package com.devmetrics.github.repository;

import com.devmetrics.github.entity.PullRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PullRequestRepository extends JpaRepository<PullRequest, Long> {

    List<PullRequest> findByRepositoryId(Long repositoryId);

    Optional<PullRequest> findByRepositoryIdAndPrNumber(Long repositoryId, Integer prNumber);

    Page<PullRequest> findByRepositoryIdOrderByCreatedAtGithubDesc(Long repositoryId, Pageable pageable);

    @Query("SELECT pr FROM PullRequest pr WHERE pr.repository.user.id = :userId ORDER BY pr.createdAtGithub DESC")
    Page<PullRequest> findByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT pr FROM PullRequest pr WHERE pr.repository.id = :repositoryId AND pr.state = :state")
    List<PullRequest> findByRepositoryIdAndState(@Param("repositoryId") Long repositoryId, @Param("state") PullRequest.PRState state);

    @Query("SELECT pr FROM PullRequest pr WHERE pr.repository.user.id = :userId AND pr.state = :state")
    List<PullRequest> findByUserIdAndState(@Param("userId") Long userId, @Param("state") PullRequest.PRState state);

    @Query("SELECT pr FROM PullRequest pr WHERE pr.repository.user.id = :userId AND pr.createdAtGithub BETWEEN :startDate AND :endDate")
    List<PullRequest> findByUserIdAndDateRange(
        @Param("userId") Long userId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT COUNT(pr) FROM PullRequest pr WHERE pr.repository.user.id = :userId AND pr.state = :state")
    Long countByUserIdAndState(@Param("userId") Long userId, @Param("state") PullRequest.PRState state);

    @Query("SELECT COUNT(pr) FROM PullRequest pr WHERE pr.repository.user.id = :userId AND pr.isMerged = true AND pr.mergedAt BETWEEN :startDate AND :endDate")
    Long countMergedByUserIdAndDateRange(
        @Param("userId") Long userId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
}
