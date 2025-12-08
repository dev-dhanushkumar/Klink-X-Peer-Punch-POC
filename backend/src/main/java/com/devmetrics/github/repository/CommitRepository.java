package com.devmetrics.github.repository;

import com.devmetrics.github.entity.Commit;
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
public interface CommitRepository extends JpaRepository<Commit, Long> {

    List<Commit> findByRepositoryId(Long repositoryId);

    Optional<Commit> findBySha(String sha);

    boolean existsBySha(String sha);

    Page<Commit> findByRepositoryIdOrderByCommitDateDesc(Long repositoryId, Pageable pageable);

    @Query("SELECT c FROM Commit c WHERE c.repository.user.id = :userId ORDER BY c.commitDate DESC")
    Page<Commit> findByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT c FROM Commit c WHERE c.repository.id = :repositoryId AND c.commitDate BETWEEN :startDate AND :endDate")
    List<Commit> findByRepositoryIdAndDateRange(
        @Param("repositoryId") Long repositoryId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT c FROM Commit c WHERE c.repository.user.id = :userId AND c.commitDate BETWEEN :startDate AND :endDate")
    List<Commit> findByUserIdAndDateRange(
        @Param("userId") Long userId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT c FROM Commit c WHERE c.authorEmail = :email OR c.authorGithubUsername = :username")
    List<Commit> findByAuthorEmailOrUsername(@Param("email") String email, @Param("username") String username);

    @Query("SELECT COUNT(c) FROM Commit c WHERE c.repository.user.id = :userId AND c.commitDate BETWEEN :startDate AND :endDate")
    Long countByUserIdAndDateRange(
        @Param("userId") Long userId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT SUM(c.additions) FROM Commit c WHERE c.repository.user.id = :userId AND c.commitDate BETWEEN :startDate AND :endDate")
    Long sumAdditionsByUserIdAndDateRange(
        @Param("userId") Long userId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT SUM(c.deletions) FROM Commit c WHERE c.repository.user.id = :userId AND c.commitDate BETWEEN :startDate AND :endDate")
    Long sumDeletionsByUserIdAndDateRange(
        @Param("userId") Long userId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
}
