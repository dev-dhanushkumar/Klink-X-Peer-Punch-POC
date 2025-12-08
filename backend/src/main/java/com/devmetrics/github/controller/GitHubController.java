package com.devmetrics.github.controller;

import com.devmetrics.common.dto.ApiResponse;
import com.devmetrics.github.dto.*;
import com.devmetrics.github.entity.Commit;
import com.devmetrics.github.entity.PullRequest;
import com.devmetrics.github.entity.Repository;
import com.devmetrics.github.repository.CommitRepository;
import com.devmetrics.github.repository.PullRequestRepository;
import com.devmetrics.github.repository.RepositoryRepository;
import com.devmetrics.github.service.GitHubApiClient;
import com.devmetrics.github.service.GitHubSyncService;
import com.devmetrics.github.service.RepositoryInsightService;
import com.devmetrics.auth.entity.User;
import com.devmetrics.auth.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/github")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "GitHub Integration", description = "GitHub data synchronization endpoints")
public class GitHubController {

    private final GitHubSyncService githubSyncService;
    private final GitHubApiClient githubApiClient;
    private final RepositoryInsightService repositoryInsightService;
    private final UserRepository userRepository;
    private final RepositoryRepository repositoryRepository;
    private final CommitRepository commitRepository;
    private final PullRequestRepository pullRequestRepository;

    @GetMapping("/sync/status")
    @Operation(summary = "Get GitHub sync status")
    public ResponseEntity<ApiResponse<SyncStatusDTO>> getSyncStatus(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Repository> repos = repositoryRepository.findByUserId(user.getId());
        long trackedCount = repos.stream().filter(Repository::getIsTracked).count();
        
        SyncStatusDTO status = SyncStatusDTO.builder()
            .isConnected(user.getGithubAccessToken() != null)
            .githubUsername(user.getGithubUsername())
            .lastSyncedAt(user.getLastGithubSyncAt())
            .totalRepositories(repos.size())
            .trackedRepositories((int) trackedCount)
            .currentSync(SyncStatusDTO.SyncProgress.builder()
                .inProgress(false)
                .build())
            .build();
        
        return ResponseEntity.ok(ApiResponse.success("Sync status retrieved", status));
    }

    @PostMapping("/sync")
    @Operation(summary = "Trigger manual GitHub data sync")
    public ResponseEntity<ApiResponse<String>> triggerSync(Authentication authentication) {
        String username = authentication.getName();
        
        log.info("Manual sync triggered by user: {}", username);
        
        // Run sync asynchronously
        CompletableFuture.runAsync(() -> {
            try {
                githubSyncService.syncUserData(username);
            } catch (Exception e) {
                log.error("Sync failed for user: {}", username, e);
            }
        });
        
        return ResponseEntity.accepted()
            .body(ApiResponse.success("Sync initiated", 
                "GitHub data synchronization started. This may take a few minutes."));
    }

    @GetMapping("/repositories")
    @Operation(summary = "Get user's GitHub repositories")
    public ResponseEntity<ApiResponse<List<RepositoryDTO>>> getRepositories(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Repository> repos = repositoryRepository.findByUserId(user.getId());
        
        List<RepositoryDTO> repoDTOs = repos.stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(ApiResponse.success("Repositories retrieved", repoDTOs));
    }

    @PutMapping("/repositories/{repositoryId}/track")
    @Operation(summary = "Enable/disable tracking for a repository")
    public ResponseEntity<ApiResponse<RepositoryDTO>> updateRepositoryTracking(
            @PathVariable Long repositoryId,
            @RequestParam Boolean tracked,
            Authentication authentication) {
        
        User user = userRepository.findByUsername(authentication.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Repository repo = repositoryRepository.findById(repositoryId)
            .orElseThrow(() -> new RuntimeException("Repository not found"));
        
        if (!repo.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        repo.setIsTracked(tracked);
        repositoryRepository.save(repo);
        
        return ResponseEntity.ok(ApiResponse.success(
            "Repository tracking updated", 
            mapToDTO(repo)));
    }

    @PostMapping("/repositories/sync")
    @Operation(summary = "Sync repositories list from GitHub")
    public ResponseEntity<ApiResponse<List<RepositoryDTO>>> syncRepositories(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Repository> repos = githubSyncService.syncUserRepositories(user);
        
        List<RepositoryDTO> repoDTOs = repos.stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(ApiResponse.success("Repositories synced", repoDTOs));
    }

    @GetMapping("/commits/{sha}/details")
    @Operation(summary = "Get commit details with message (fetched on-demand from GitHub)")
    public ResponseEntity<ApiResponse<CommitDetailsDTO>> getCommitDetails(
            @PathVariable String sha,
            Authentication authentication) {
        
        User user = userRepository.findByUsername(authentication.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Commit commit = commitRepository.findBySha(sha)
            .orElseThrow(() -> new RuntimeException("Commit not found"));
        
        Repository repo = commit.getRepository();
        String[] parts = repo.getFullName().split("/");
        String owner = parts[0];
        String repoName = parts[1];
        
        // Fetch fresh data from GitHub API
        Map<String, Object> githubData = githubApiClient.getCommitDetails(
            user.getGithubAccessToken(), owner, repoName, sha);
        
        if (githubData == null || githubData.isEmpty()) {
            throw new RuntimeException("Failed to fetch commit details from GitHub");
        }
        
        @SuppressWarnings("unchecked")
        Map<String, Object> commitInfo = (Map<String, Object>) githubData.get("commit");
        String message = (String) commitInfo.get("message");
        
        CommitDetailsDTO dto = CommitDetailsDTO.builder()
            .sha(commit.getSha())
            .message(message) // Fresh from GitHub
            .authorName(commit.getAuthorName())
            .authorEmail(commit.getAuthorEmail())
            .authorGithubUsername(commit.getAuthorGithubUsername())
            .committerName(commit.getCommitterName())
            .committerEmail(commit.getCommitterEmail())
            .commitDate(commit.getCommitDate())
            .additions(commit.getAdditions())
            .deletions(commit.getDeletions())
            .totalChanges(commit.getTotalChanges())
            .filesChanged(commit.getFilesChanged())
            .htmlUrl((String) githubData.get("html_url"))
            .build();
        
        return ResponseEntity.ok(ApiResponse.success("Commit details", dto));
    }

    @GetMapping("/pull-requests/{repositoryId}/{prNumber}/details")
    @Operation(summary = "Get PR details with description (fetched on-demand from GitHub)")
    public ResponseEntity<ApiResponse<PullRequestDetailsDTO>> getPullRequestDetails(
            @PathVariable Long repositoryId,
            @PathVariable Integer prNumber,
            Authentication authentication) {
        
        User user = userRepository.findByUsername(authentication.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Repository repo = repositoryRepository.findById(repositoryId)
            .orElseThrow(() -> new RuntimeException("Repository not found"));
        
        PullRequest pr = pullRequestRepository.findByRepositoryIdAndPrNumber(repositoryId, prNumber)
            .orElseThrow(() -> new RuntimeException("Pull request not found"));
        
        String[] parts = repo.getFullName().split("/");
        String owner = parts[0];
        String repoName = parts[1];
        
        // Fetch fresh data from GitHub API
        Map<String, Object> githubData = githubApiClient.getPullRequestDetails(
            user.getGithubAccessToken(), owner, repoName, prNumber);
        
        if (githubData == null || githubData.isEmpty()) {
            throw new RuntimeException("Failed to fetch PR details from GitHub");
        }
        
        PullRequestDetailsDTO dto = PullRequestDetailsDTO.builder()
            .prNumber(pr.getPrNumber())
            .title(pr.getTitle())
            .description((String) githubData.get("body")) // Fresh from GitHub
            .state(pr.getState().name())
            .authorUsername(pr.getAuthorUsername())
            .authorAvatarUrl(pr.getAuthorAvatarUrl())
            .htmlUrl(pr.getHtmlUrl())
            .headBranch(pr.getHeadBranch())
            .baseBranch(pr.getBaseBranch())
            .isMerged(pr.getIsMerged())
            .mergedAt(pr.getMergedAt())
            .mergedByUsername(pr.getMergedByUsername())
            .closedAt(pr.getClosedAt())
            .additions(pr.getAdditions())
            .deletions(pr.getDeletions())
            .changedFiles(pr.getChangedFiles())
            .commentsCount(pr.getCommentsCount())
            .reviewCommentsCount(pr.getReviewCommentsCount())
            .commitsCount(pr.getCommitsCount())
            .createdAt(pr.getCreatedAtGithub())
            .updatedAt(pr.getUpdatedAtGithub())
            .build();
        
        return ResponseEntity.ok(ApiResponse.success("PR details", dto));
    }

    private RepositoryDTO mapToDTO(Repository repo) {
        return RepositoryDTO.builder()
            .id(repo.getId())
            .githubRepoId(repo.getGithubRepoId())
            .name(repo.getName())
            .fullName(repo.getFullName())
            .description(repo.getDescription())
            .htmlUrl(repo.getHtmlUrl())
            .isPrivate(repo.getIsPrivate())
            .isFork(repo.getIsFork())
            .isTracked(repo.getIsTracked())
            .primaryLanguage(repo.getPrimaryLanguage())
            .starsCount(repo.getStarsCount())
            .forksCount(repo.getForksCount())
            .openIssuesCount(repo.getOpenIssuesCount())
            .lastSyncedAt(repo.getLastSyncedAt())
            .createdAtGithub(repo.getCreatedAtGithub())
            .updatedAtGithub(repo.getUpdatedAtGithub())
            .build();
    }

    // ========== Phase 5: Repository Tracking & Insights ==========

    @GetMapping("/repositories/{repositoryId}/activity")
    @Operation(summary = "Get repository activity summary", description = "Get comprehensive activity metrics for a specific repository")
    public ResponseEntity<ApiResponse<RepositoryActivityDTO>> getRepositoryActivity(
            @PathVariable Long repositoryId,
            Authentication authentication) {
        
        verifyRepositoryAccess(repositoryId, authentication.getName());
        RepositoryActivityDTO activity = repositoryInsightService.getRepositoryActivity(repositoryId);
        
        return ResponseEntity.ok(ApiResponse.success("Repository activity retrieved", activity));
    }

    @GetMapping("/repositories/{repositoryId}/insights")
    @Operation(summary = "Get detailed repository insights", description = "Get comprehensive insights including contributor stats, coding patterns, and health metrics")
    public ResponseEntity<ApiResponse<RepositoryInsightDTO>> getRepositoryInsights(
            @PathVariable Long repositoryId,
            Authentication authentication) {
        
        verifyRepositoryAccess(repositoryId, authentication.getName());
        RepositoryInsightDTO insights = repositoryInsightService.getRepositoryInsights(repositoryId);
        
        return ResponseEntity.ok(ApiResponse.success("Repository insights retrieved", insights));
    }

    @GetMapping("/repositories/compare")
    @Operation(summary = "Compare two repositories", description = "Compare activity and metrics between two repositories")
    public ResponseEntity<ApiResponse<RepositoryComparisonDTO>> compareRepositories(
            @RequestParam Long repo1Id,
            @RequestParam Long repo2Id,
            Authentication authentication) {
        
        verifyRepositoryAccess(repo1Id, authentication.getName());
        verifyRepositoryAccess(repo2Id, authentication.getName());
        
        RepositoryComparisonDTO comparison = repositoryInsightService.compareRepositories(repo1Id, repo2Id);
        
        return ResponseEntity.ok(ApiResponse.success("Repository comparison", comparison));
    }

    @PostMapping("/repositories/batch-track")
    @Operation(summary = "Update tracking status for multiple repositories", description = "Enable or disable tracking for multiple repositories at once")
    public ResponseEntity<ApiResponse<String>> batchUpdateTracking(
            @RequestBody BatchTrackingRequest request,
            Authentication authentication) {
        
        User user = userRepository.findByUsername(authentication.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        int updated = 0;
        for (Long repoId : request.getRepositoryIds()) {
            Repository repo = repositoryRepository.findById(repoId).orElse(null);
            if (repo != null && repo.getUser().getId().equals(user.getId())) {
                repo.setIsTracked(request.getTracked());
                repositoryRepository.save(repo);
                updated++;
            }
        }
        
        return ResponseEntity.ok(ApiResponse.success(
            updated + " repositories tracking status updated", null));
    }

    @GetMapping("/repositories/active")
    @Operation(summary = "Get active repositories", description = "Get repositories with activity in the last 30 days")
    public ResponseEntity<ApiResponse<List<RepositoryActivityDTO>>> getActiveRepositories(
            Authentication authentication) {
        
        User user = userRepository.findByUsername(authentication.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Repository> repos = repositoryRepository.findByUserId(user.getId());
        List<RepositoryActivityDTO> activeRepos = repos.stream()
            .map(repo -> repositoryInsightService.getRepositoryActivity(repo.getId()))
            .filter(activity -> activity.getCommitsLast30Days() > 0)
            .sorted((a, b) -> Double.compare(b.getActivityScore(), a.getActivityScore()))
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(ApiResponse.success("Active repositories retrieved", activeRepos));
    }

    @GetMapping("/repositories/inactive")
    @Operation(summary = "Get inactive repositories", description = "Get repositories with no activity in the last 30 days")
    public ResponseEntity<ApiResponse<List<RepositoryActivityDTO>>> getInactiveRepositories(
            Authentication authentication) {
        
        User user = userRepository.findByUsername(authentication.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Repository> repos = repositoryRepository.findByUserId(user.getId());
        List<RepositoryActivityDTO> inactiveRepos = repos.stream()
            .map(repo -> repositoryInsightService.getRepositoryActivity(repo.getId()))
            .filter(activity -> activity.getCommitsLast30Days() == 0)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(ApiResponse.success("Inactive repositories retrieved", inactiveRepos));
    }

    // Helper method
    private void verifyRepositoryAccess(Long repositoryId, String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Repository repo = repositoryRepository.findById(repositoryId)
            .orElseThrow(() -> new RuntimeException("Repository not found"));
        
        if (!repo.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access to repository");
        }
    }
}

