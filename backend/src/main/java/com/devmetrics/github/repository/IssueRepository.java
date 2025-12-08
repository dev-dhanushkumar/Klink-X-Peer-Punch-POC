package com.devmetrics.github.repository;

import com.devmetrics.github.entity.Issue;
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
public interface IssueRepository extends JpaRepository<Issue, Long> {

    List<Issue> findByRepositoryId(Long repositoryId);

    Optional<Issue> findByRepositoryIdAndIssueNumber(Long repositoryId, Integer issueNumber);

    Page<Issue> findByRepositoryIdOrderByCreatedAtGithubDesc(Long repositoryId, Pageable pageable);

    @Query("SELECT i FROM Issue i WHERE i.repository.user.id = :userId ORDER BY i.createdAtGithub DESC")
    Page<Issue> findByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT i FROM Issue i WHERE i.repository.id = :repositoryId AND i.state = :state")
    List<Issue> findByRepositoryIdAndState(@Param("repositoryId") Long repositoryId, @Param("state") Issue.IssueState state);

    @Query("SELECT i FROM Issue i WHERE i.repository.user.id = :userId AND i.state = :state")
    List<Issue> findByUserIdAndState(@Param("userId") Long userId, @Param("state") Issue.IssueState state);

    @Query("SELECT i FROM Issue i WHERE i.repository.user.id = :userId AND i.createdAtGithub BETWEEN :startDate AND :endDate")
    List<Issue> findByUserIdAndDateRange(
        @Param("userId") Long userId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT COUNT(i) FROM Issue i WHERE i.repository.user.id = :userId AND i.state = :state")
    Long countByUserIdAndState(@Param("userId") Long userId, @Param("state") Issue.IssueState state);

    @Query("SELECT COUNT(i) FROM Issue i WHERE i.repository.user.id = :userId AND i.isPullRequest = false")
    Long countRealIssuesByUserId(@Param("userId") Long userId);
}
