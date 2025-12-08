package com.devmetrics.github.repository;

import com.devmetrics.github.entity.RepositoryLanguage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RepositoryLanguageRepository extends JpaRepository<RepositoryLanguage, Long> {

    List<RepositoryLanguage> findByRepositoryId(Long repositoryId);
    
    Optional<RepositoryLanguage> findByRepositoryIdAndLanguage(Long repositoryId, String language);

    @Query("SELECT rl FROM RepositoryLanguage rl WHERE rl.repository.user.id = :userId ORDER BY rl.bytesCount DESC")
    List<RepositoryLanguage> findByUserId(@Param("userId") Long userId);

    @Query("SELECT rl.language, SUM(rl.bytesCount) as totalBytes " +
           "FROM RepositoryLanguage rl " +
           "WHERE rl.repository.user.id = :userId " +
           "GROUP BY rl.language " +
           "ORDER BY totalBytes DESC")
    List<Object[]> findLanguageDistributionByUserId(@Param("userId") Long userId);

    void deleteByRepositoryId(Long repositoryId);
}
