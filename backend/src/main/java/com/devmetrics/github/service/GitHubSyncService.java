package com.devmetrics.github.service;

import com.devmetrics.auth.entity.User;
import com.devmetrics.auth.repository.UserRepository;
import com.devmetrics.github.entity.*;
import com.devmetrics.github.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service to sync GitHub data (repositories, commits, PRs, issues) to database
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GitHubSyncService {

    private final GitHubApiClient githubApiClient;
    private final UserRepository userRepository;
    private final RepositoryRepository repositoryRepository;
    private final CommitRepository commitRepository;
    private final PullRequestRepository pullRequestRepository;
    private final IssueRepository issueRepository;
    private final RepositoryLanguageRepository repositoryLanguageRepository;

    @Value("${github.sync.initial-commit-limit:100}")
    private int initialCommitLimit;

    @Value("${github.sync.max-repositories:100}")
    private int maxRepositories;

    /**
     * Sync all data for a user (repositories, commits, PRs, issues)
     */
    @Transactional
    public void syncUserData(String username) {
        log.info("Starting full sync for user: {}", username);
        
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found: " + username));
        
        if (user.getGithubAccessToken() == null) {
            throw new IllegalStateException("User has no GitHub access token");
        }
        
        // Sync repositories
        List<Repository> repositories = syncUserRepositories(user);
        
        // Sync data for each repository
        for (Repository repo : repositories) {
            if (repo.getIsTracked()) {
                syncRepositoryData(user, repo);
            }
        }
        
        // Update last sync time
        user.setLastGithubSyncAt(LocalDateTime.now());
        userRepository.save(user);
        
        log.info("Completed full sync for user: {} ({} repositories synced)", 
            username, repositories.size());
    }

    /**
     * Sync repositories for a user
     */
    @Transactional
    public List<Repository> syncUserRepositories(User user) {
        log.info("Syncing repositories for user: {}", user.getUsername());
        
        int page = 1;
        int perPage = 30;
        int totalFetched = 0;
        
        while (totalFetched < maxRepositories) {
            List<Map<String, Object>> repos = githubApiClient.getUserRepositories(
                user.getGithubAccessToken(), page, perPage);
            
            if (repos == null || repos.isEmpty()) {
                break;
            }
            
            for (Map<String, Object> repoData : repos) {
                saveOrUpdateRepository(user, repoData);
                totalFetched++;
            }
            
            if (repos.size() < perPage) {
                break; // Last page
            }
            
            page++;
        }
        
        return repositoryRepository.findByUserId(user.getId());
    }

    /**
     * Sync all data for a specific repository
     */
    @Transactional
    public void syncRepositoryData(User user, Repository repository) {
        log.info("Syncing data for repository: {}", repository.getFullName());
        
        String[] parts = repository.getFullName().split("/");
        if (parts.length != 2) {
            log.error("Invalid repository full name: {}", repository.getFullName());
            return;
        }
        
        String owner = parts[0];
        String repoName = parts[1];
        
        try {
            // Sync commits
            syncRepositoryCommits(user, repository, owner, repoName);
            
            // Sync pull requests
            syncRepositoryPullRequests(user, repository, owner, repoName);
            
            // Sync issues
            syncRepositoryIssues(user, repository, owner, repoName);
            
            // Sync languages
            syncRepositoryLanguages(user, repository, owner, repoName);
            
            // Update last sync time
            repository.setLastSyncedAt(LocalDateTime.now());
            repositoryRepository.save(repository);
            
        } catch (Exception e) {
            log.error("Failed to sync repository data for {}", repository.getFullName(), e);
        }
    }

    /**
     * Sync commits for a repository
     */
    private void syncRepositoryCommits(User user, Repository repository, String owner, String repoName) {
        log.debug("Syncing commits for repository: {}/{}", owner, repoName);
        
        String since = repository.getLastSyncedAt() != null 
            ? repository.getLastSyncedAt().format(DateTimeFormatter.ISO_DATE_TIME) 
            : null;
        
        int page = 1;
        int perPage = 100;
        int totalSynced = 0;
        
        while (totalSynced < initialCommitLimit) {
            List<Map<String, Object>> commits = githubApiClient.getRepositoryCommits(
                user.getGithubAccessToken(), owner, repoName, since, page, perPage);
            
            if (commits == null || commits.isEmpty()) {
                break;
            }
            
            for (Map<String, Object> commitData : commits) {
                saveOrUpdateCommit(repository, commitData);
                totalSynced++;
            }
            
            if (commits.size() < perPage || totalSynced >= initialCommitLimit) {
                break;
            }
            
            page++;
        }
        
        log.info("Synced {} commits for {}/{}", totalSynced, owner, repoName);
    }

    /**
     * Sync pull requests for a repository
     */
    private void syncRepositoryPullRequests(User user, Repository repository, String owner, String repoName) {
        log.debug("Syncing pull requests for repository: {}/{}", owner, repoName);
        
        // Sync open PRs
        syncPRsByState(user, repository, owner, repoName, "open");
        
        // Sync closed PRs
        syncPRsByState(user, repository, owner, repoName, "closed");
    }

    private void syncPRsByState(User user, Repository repository, String owner, String repoName, String state) {
        int page = 1;
        int perPage = 100;
        int totalSynced = 0;
        int maxPRs = 50; // Limit PRs per state
        
        while (totalSynced < maxPRs) {
            List<Map<String, Object>> prs = githubApiClient.getRepositoryPullRequests(
                user.getGithubAccessToken(), owner, repoName, state, page, perPage);
            
            if (prs == null || prs.isEmpty()) {
                break;
            }
            
            for (Map<String, Object> prData : prs) {
                saveOrUpdatePullRequest(repository, prData);
                totalSynced++;
            }
            
            if (prs.size() < perPage || totalSynced >= maxPRs) {
                break;
            }
            
            page++;
        }
        
        log.info("Synced {} {} pull requests for {}/{}", totalSynced, state, owner, repoName);
    }

    /**
     * Sync issues for a repository
     */
    private void syncRepositoryIssues(User user, Repository repository, String owner, String repoName) {
        log.debug("Syncing issues for repository: {}/{}", owner, repoName);
        
        // Sync open issues
        syncIssuesByState(user, repository, owner, repoName, "open");
        
        // Sync closed issues
        syncIssuesByState(user, repository, owner, repoName, "closed");
    }

    private void syncIssuesByState(User user, Repository repository, String owner, String repoName, String state) {
        int page = 1;
        int perPage = 100;
        int totalSynced = 0;
        int maxIssues = 50; // Limit issues per state
        
        while (totalSynced < maxIssues) {
            List<Map<String, Object>> issues = githubApiClient.getRepositoryIssues(
                user.getGithubAccessToken(), owner, repoName, state, page, perPage);
            
            if (issues == null || issues.isEmpty()) {
                break;
            }
            
            for (Map<String, Object> issueData : issues) {
                // Skip pull requests (GitHub API returns PRs as issues)
                if (issueData.containsKey("pull_request")) {
                    continue;
                }
                
                saveOrUpdateIssue(repository, issueData);
                totalSynced++;
            }
            
            if (issues.size() < perPage || totalSynced >= maxIssues) {
                break;
            }
            
            page++;
        }
        
        log.info("Synced {} {} issues for {}/{}", totalSynced, state, owner, repoName);
    }

    /**
     * Sync languages for a repository
     */
    private void syncRepositoryLanguages(User user, Repository repository, String owner, String repoName) {
        Map<String, Long> languages = githubApiClient.getRepositoryLanguages(
            user.getGithubAccessToken(), owner, repoName);
        
        if (languages == null || languages.isEmpty()) {
            return;
        }
        
        // Calculate total bytes
        long totalBytes = languages.values().stream().mapToLong(Long::longValue).sum();
        
        // Save or update languages
        for (Map.Entry<String, Long> entry : languages.entrySet()) {
            String languageName = entry.getKey();
            Long bytes = entry.getValue();
            double percentage = (bytes * 100.0) / totalBytes;
            
            Optional<RepositoryLanguage> existingLang = repositoryLanguageRepository
                .findByRepositoryIdAndLanguage(repository.getId(), languageName);
            
            RepositoryLanguage lang;
            if (existingLang.isPresent()) {
                lang = existingLang.get();
            } else {
                lang = new RepositoryLanguage();
                lang.setRepository(repository);
                lang.setLanguage(languageName);
            }
            
            lang.setBytesCount(bytes);
            lang.setPercentage(percentage);
            repositoryLanguageRepository.save(lang);
        }
        
        log.info("Synced {} languages for {}/{}", languages.size(), owner, repoName);
    }

    // Helper methods to save entities

    private Repository saveOrUpdateRepository(User user, Map<String, Object> repoData) {
        Long githubRepoId = ((Number) repoData.get("id")).longValue();
        
        Optional<Repository> existing = repositoryRepository.findByGithubRepoId(githubRepoId);
        
        Repository repo;
        if (existing.isPresent()) {
            repo = existing.get();
        } else {
            repo = new Repository();
            repo.setUser(user);
            repo.setGithubRepoId(githubRepoId);
            repo.setIsTracked(true); // Auto-track new repositories
        }
        
        repo.setName((String) repoData.get("name"));
        repo.setFullName((String) repoData.get("full_name"));
        repo.setDescription((String) repoData.get("description"));
        repo.setHtmlUrl((String) repoData.get("html_url"));
        repo.setCloneUrl((String) repoData.get("clone_url"));
        repo.setIsPrivate((Boolean) repoData.getOrDefault("private", false));
        repo.setIsFork((Boolean) repoData.getOrDefault("fork", false));
        repo.setPrimaryLanguage((String) repoData.get("language"));
        repo.setStarsCount(((Number) repoData.getOrDefault("stargazers_count", 0)).intValue());
        repo.setForksCount(((Number) repoData.getOrDefault("forks_count", 0)).intValue());
        repo.setOpenIssuesCount(((Number) repoData.getOrDefault("open_issues_count", 0)).intValue());
        repo.setWatchersCount(((Number) repoData.getOrDefault("watchers_count", 0)).intValue());
        repo.setSizeKb(((Number) repoData.getOrDefault("size", 0)).longValue());
        repo.setDefaultBranch((String) repoData.getOrDefault("default_branch", "main"));
        
        // Extract owner info from owner object or full_name
        if (repoData.containsKey("owner") && repoData.get("owner") != null) {
            @SuppressWarnings("unchecked")
            Map<String, Object> owner = (Map<String, Object>) repoData.get("owner");
            repo.setOwnerLogin((String) owner.get("login"));
            repo.setOwnerAvatarUrl((String) owner.get("avatar_url"));
        } else {
            // Fallback: extract owner from full_name (format: "owner/repo")
            String fullName = (String) repoData.get("full_name");
            if (fullName != null && fullName.contains("/")) {
                repo.setOwnerLogin(fullName.split("/")[0]);
            } else {
                repo.setOwnerLogin(user.getGithubUsername()); // Use current user's username
            }
        }
        
        if (repoData.get("created_at") != null) {
            repo.setCreatedAtGithub(parseGitHubDate((String) repoData.get("created_at")));
        }
        if (repoData.get("updated_at") != null) {
            repo.setUpdatedAtGithub(parseGitHubDate((String) repoData.get("updated_at")));
        }
        if (repoData.get("pushed_at") != null) {
            repo.setPushedAtGithub(parseGitHubDate((String) repoData.get("pushed_at")));
        }
        
        return repositoryRepository.save(repo);
    }

    private void saveOrUpdateCommit(Repository repository, Map<String, Object> commitData) {
        String sha = (String) commitData.get("sha");
        
        if (commitRepository.existsBySha(sha)) {
            return; // Commit already exists
        }
        
        @SuppressWarnings("unchecked")
        Map<String, Object> commitInfo = (Map<String, Object>) commitData.get("commit");
        
        @SuppressWarnings("unchecked")
        Map<String, Object> author = (Map<String, Object>) commitInfo.get("author");
        
        Commit commit = new Commit();
        commit.setRepository(repository);
        commit.setSha(sha);
        commit.setAuthorName((String) author.get("name"));
        commit.setAuthorEmail((String) author.get("email"));
        commit.setCommitDate(parseGitHubDate((String) author.get("date")));
        
        // Get author GitHub username if available
        if (commitData.get("author") != null) {
            @SuppressWarnings("unchecked")
            Map<String, Object> authorData = (Map<String, Object>) commitData.get("author");
            commit.setAuthorGithubUsername((String) authorData.get("login"));
        }
        
        commitRepository.save(commit);
    }

    private void saveOrUpdatePullRequest(Repository repository, Map<String, Object> prData) {
        Integer prNumber = ((Number) prData.get("number")).intValue();
        
        Optional<PullRequest> existing = pullRequestRepository
            .findByRepositoryIdAndPrNumber(repository.getId(), prNumber);
        
        PullRequest pr;
        if (existing.isPresent()) {
            pr = existing.get();
        } else {
            pr = new PullRequest();
            pr.setRepository(repository);
            pr.setPrNumber(prNumber);
        }
        
        pr.setTitle((String) prData.get("title"));
        pr.setState(PullRequest.PRState.valueOf(((String) prData.get("state")).toUpperCase()));
        
        @SuppressWarnings("unchecked")
        Map<String, Object> user = (Map<String, Object>) prData.get("user");
        if (user != null) {
            pr.setAuthorUsername((String) user.get("login"));
            pr.setAuthorAvatarUrl((String) user.get("avatar_url"));
        }
        
        if (prData.get("created_at") != null) {
            pr.setCreatedAtGithub(parseGitHubDate((String) prData.get("created_at")));
        }
        if (prData.get("updated_at") != null) {
            pr.setUpdatedAtGithub(parseGitHubDate((String) prData.get("updated_at")));
        }
        if (prData.get("merged_at") != null) {
            pr.setMergedAt(parseGitHubDate((String) prData.get("merged_at")));
            pr.setIsMerged(true);
        }
        if (prData.get("closed_at") != null) {
            pr.setClosedAt(parseGitHubDate((String) prData.get("closed_at")));
        }
        
        pullRequestRepository.save(pr);
    }

    private void saveOrUpdateIssue(Repository repository, Map<String, Object> issueData) {
        Integer issueNumber = ((Number) issueData.get("number")).intValue();
        
        Optional<Issue> existing = issueRepository
            .findByRepositoryIdAndIssueNumber(repository.getId(), issueNumber);
        
        Issue issue;
        if (existing.isPresent()) {
            issue = existing.get();
        } else {
            issue = new Issue();
            issue.setRepository(repository);
            issue.setIssueNumber(issueNumber);
        }
        
        issue.setTitle((String) issueData.get("title"));
        issue.setBody((String) issueData.get("body"));
        issue.setState(Issue.IssueState.valueOf(((String) issueData.get("state")).toUpperCase()));
        
        @SuppressWarnings("unchecked")
        Map<String, Object> user = (Map<String, Object>) issueData.get("user");
        if (user != null) {
            issue.setAuthorUsername((String) user.get("login"));
            issue.setAuthorAvatarUrl((String) user.get("avatar_url"));
        }
        
        issue.setCommentsCount(((Number) issueData.getOrDefault("comments", 0)).intValue());
        
        if (issueData.get("created_at") != null) {
            issue.setCreatedAtGithub(parseGitHubDate((String) issueData.get("created_at")));
        }
        if (issueData.get("updated_at") != null) {
            issue.setUpdatedAtGithub(parseGitHubDate((String) issueData.get("updated_at")));
        }
        if (issueData.get("closed_at") != null) {
            issue.setClosedAt(parseGitHubDate((String) issueData.get("closed_at")));
        }
        
        issueRepository.save(issue);
    }

    private LocalDateTime parseGitHubDate(String dateString) {
        try {
            return ZonedDateTime.parse(dateString).toLocalDateTime();
        } catch (Exception e) {
            log.warn("Failed to parse GitHub date: {}", dateString);
            return LocalDateTime.now();
        }
    }
}
