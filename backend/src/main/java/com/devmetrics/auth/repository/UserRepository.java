package com.devmetrics.auth.repository;

import com.devmetrics.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);

    Optional<User> findByGithubId(String githubId);

    Optional<User> findByGithubUsername(String githubUsername);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByGithubId(String githubId);

    @Query("SELECT u FROM User u WHERE u.email = :email AND u.isDeleted = false")
    Optional<User> findActiveByEmail(@Param("email") String email);

    @Query("SELECT u FROM User u WHERE u.username = :username AND u.isDeleted = false AND u.isActive = true")
    Optional<User> findActiveByUsername(@Param("username") String username);

    @Query("SELECT u FROM User u WHERE u.lastGithubSyncAt < :beforeDate AND u.isActive = true")
    java.util.List<User> findUsersNeedingSync(@Param("beforeDate") LocalDateTime beforeDate);
}
