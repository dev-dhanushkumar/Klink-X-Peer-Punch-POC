package com.devmetrics.github.service;

import com.devmetrics.common.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * Low-level GitHub API HTTP client
 * Handles rate limiting, authentication, and API calls
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GitHubApiClient {

    private final RestTemplate restTemplate;

    @Value("${github.api.base.url}")
    private String githubApiBaseUrl;

    /**
     * Get authenticated user's repositories
     */
    public List<Map<String, Object>> getUserRepositories(String accessToken, int page, int perPage) {
        String url = githubApiBaseUrl + "/user/repos?page=" + page + "&per_page=" + perPage + "&sort=updated&direction=desc";
        
        HttpHeaders headers = createHeaders(accessToken);
        HttpEntity<String> request = new HttpEntity<>(headers);
        
        try {
            ResponseEntity<List<Map<String, Object>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {}
            );
            
            log.info("Fetched {} repositories from GitHub (page {})", 
                response.getBody() != null ? response.getBody().size() : 0, page);
            
            return response.getBody();
        } catch (Exception e) {
            log.error("Failed to fetch repositories from GitHub", e);
            throw new BadRequestException("Failed to fetch repositories: " + e.getMessage());
        }
    }

    /**
     * Get commits for a specific repository
     */
    public List<Map<String, Object>> getRepositoryCommits(String accessToken, String owner, String repo, 
                                                          String since, int page, int perPage) {
        String url = githubApiBaseUrl + "/repos/" + owner + "/" + repo + "/commits?page=" + page 
            + "&per_page=" + perPage;
        
        if (since != null && !since.isEmpty()) {
            url += "&since=" + since;
        }
        
        HttpHeaders headers = createHeaders(accessToken);
        HttpEntity<String> request = new HttpEntity<>(headers);
        
        try {
            ResponseEntity<List<Map<String, Object>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {}
            );
            
            log.debug("Fetched {} commits for {}/{} (page {})", 
                response.getBody() != null ? response.getBody().size() : 0, owner, repo, page);
            
            return response.getBody();
        } catch (Exception e) {
            log.error("Failed to fetch commits for {}/{}", owner, repo, e);
            throw new BadRequestException("Failed to fetch commits: " + e.getMessage());
        }
    }

    /**
     * Get pull requests for a repository
     */
    public List<Map<String, Object>> getRepositoryPullRequests(String accessToken, String owner, String repo,
                                                               String state, int page, int perPage) {
        String url = githubApiBaseUrl + "/repos/" + owner + "/" + repo + "/pulls?state=" + state 
            + "&page=" + page + "&per_page=" + perPage + "&sort=updated&direction=desc";
        
        HttpHeaders headers = createHeaders(accessToken);
        HttpEntity<String> request = new HttpEntity<>(headers);
        
        try {
            ResponseEntity<List<Map<String, Object>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {}
            );
            
            log.debug("Fetched {} pull requests for {}/{} (page {})", 
                response.getBody() != null ? response.getBody().size() : 0, owner, repo, page);
            
            return response.getBody();
        } catch (Exception e) {
            log.error("Failed to fetch pull requests for {}/{}", owner, repo, e);
            throw new BadRequestException("Failed to fetch pull requests: " + e.getMessage());
        }
    }

    /**
     * Get issues for a repository
     */
    public List<Map<String, Object>> getRepositoryIssues(String accessToken, String owner, String repo,
                                                         String state, int page, int perPage) {
        String url = githubApiBaseUrl + "/repos/" + owner + "/" + repo + "/issues?state=" + state 
            + "&page=" + page + "&per_page=" + perPage + "&sort=updated&direction=desc";
        
        HttpHeaders headers = createHeaders(accessToken);
        HttpEntity<String> request = new HttpEntity<>(headers);
        
        try {
            ResponseEntity<List<Map<String, Object>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {}
            );
            
            log.debug("Fetched {} issues for {}/{} (page {})", 
                response.getBody() != null ? response.getBody().size() : 0, owner, repo, page);
            
            return response.getBody();
        } catch (Exception e) {
            log.error("Failed to fetch issues for {}/{}", owner, repo, e);
            throw new BadRequestException("Failed to fetch issues: " + e.getMessage());
        }
    }

    /**
     * Get languages for a repository
     */
    public Map<String, Long> getRepositoryLanguages(String accessToken, String owner, String repo) {
        String url = githubApiBaseUrl + "/repos/" + owner + "/" + repo + "/languages";
        
        HttpHeaders headers = createHeaders(accessToken);
        HttpEntity<String> request = new HttpEntity<>(headers);
        
        try {
            ResponseEntity<Map<String, Long>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<Map<String, Long>>() {}
            );
            
            return response.getBody();
        } catch (Exception e) {
            log.error("Failed to fetch languages for {}/{}", owner, repo, e);
            return Map.of();
        }
    }

    /**
     * Get detailed commit information
     */
    public Map<String, Object> getCommitDetails(String accessToken, String owner, String repo, String sha) {
        String url = githubApiBaseUrl + "/repos/" + owner + "/" + repo + "/commits/" + sha;
        
        HttpHeaders headers = createHeaders(accessToken);
        HttpEntity<String> request = new HttpEntity<>(headers);
        
        try {
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<Map<String, Object>>() {}
            );
            
            return response.getBody();
        } catch (Exception e) {
            log.error("Failed to fetch commit details for {}/{}/{}", owner, repo, sha, e);
            return Map.of();
        }
    }

    /**
     * Get pull request details including description (on-demand fetch)
     */
    public Map<String, Object> getPullRequestDetails(String accessToken, String owner, String repo, int prNumber) {
        String url = githubApiBaseUrl + "/repos/" + owner + "/" + repo + "/pulls/" + prNumber;
        
        HttpHeaders headers = createHeaders(accessToken);
        HttpEntity<String> request = new HttpEntity<>(headers);
        
        try {
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<Map<String, Object>>() {}
            );
            
            return response.getBody();
        } catch (Exception e) {
            log.error("Failed to fetch PR details for {}/{}/{}: {}", owner, repo, prNumber, e.getMessage());
            return Map.of();
        }
    }

    /**
     * Get issue details including body (on-demand fetch)
     */
    public Map<String, Object> getIssueDetails(String accessToken, String owner, String repo, int issueNumber) {
        String url = githubApiBaseUrl + "/repos/" + owner + "/" + repo + "/issues/" + issueNumber;
        
        HttpHeaders headers = createHeaders(accessToken);
        HttpEntity<String> request = new HttpEntity<>(headers);
        
        try {
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<Map<String, Object>>() {}
            );
            
            return response.getBody();
        } catch (Exception e) {
            log.error("Failed to fetch issue details for {}/{}/{}: {}", owner, repo, issueNumber, e.getMessage());
            return Map.of();
        }
    }

    /**
     * Check GitHub API rate limit status
     */
    public Map<String, Object> getRateLimit(String accessToken) {
        String url = githubApiBaseUrl + "/rate_limit";
        
        HttpHeaders headers = createHeaders(accessToken);
        HttpEntity<String> request = new HttpEntity<>(headers);
        
        try {
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<Map<String, Object>>() {}
            );
            
            return response.getBody();
        } catch (Exception e) {
            log.error("Failed to fetch rate limit info", e);
            return Map.of();
        }
    }

    private HttpHeaders createHeaders(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);
        headers.set("Accept", "application/vnd.github+json");
        headers.set("X-GitHub-Api-Version", "2022-11-28");
        return headers;
    }
}
