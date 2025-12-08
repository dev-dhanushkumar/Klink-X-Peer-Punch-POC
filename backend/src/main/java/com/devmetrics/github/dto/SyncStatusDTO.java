package com.devmetrics.github.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SyncStatusDTO {
    
    private Boolean isConnected;
    private String githubUsername;
    private LocalDateTime lastSyncedAt;
    private Integer totalRepositories;
    private Integer trackedRepositories;
    private SyncProgress currentSync;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SyncProgress {
        private Boolean inProgress;
        private String status;
        private Integer repositoriesProcessed;
        private Integer totalRepositories;
        private LocalDateTime startedAt;
    }
}
