package com.devmetrics.analytics.controller;

import com.devmetrics.analytics.dto.AnalyticsOverviewDTO;
import com.devmetrics.analytics.dto.ContributionHeatmapDTO;
import com.devmetrics.analytics.dto.LanguageStatsDTO;
import com.devmetrics.analytics.service.AnalyticsService;
import com.devmetrics.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Analytics", description = "Developer analytics and insights endpoints")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/overview")
    @Operation(summary = "Get analytics overview", description = "Get comprehensive analytics overview including commits, languages, streaks, and active hours")
    public ResponseEntity<ApiResponse<AnalyticsOverviewDTO>> getOverview(Authentication authentication) {
        String username = authentication.getName();
        AnalyticsOverviewDTO overview = analyticsService.getAnalyticsOverview(username);
        return ResponseEntity.ok(ApiResponse.success("Analytics overview", overview));
    }

    @GetMapping("/heatmap")
    @Operation(summary = "Get contribution heatmap", description = "Get contribution heatmap data for GitHub-style calendar view")
    public ResponseEntity<ApiResponse<List<ContributionHeatmapDTO>>> getHeatmap(
            @RequestParam(defaultValue = "365") int days,
            Authentication authentication) {
        
        String username = authentication.getName();
        List<ContributionHeatmapDTO> heatmap = analyticsService.getContributionHeatmap(username, days);
        return ResponseEntity.ok(ApiResponse.success("Contribution heatmap", heatmap));
    }

    @GetMapping("/languages")
    @Operation(summary = "Get language statistics", description = "Get programming language usage statistics across all repositories")
    public ResponseEntity<ApiResponse<List<LanguageStatsDTO>>> getLanguages(Authentication authentication) {
        String username = authentication.getName();
        AnalyticsOverviewDTO overview = analyticsService.getAnalyticsOverview(username);
        return ResponseEntity.ok(ApiResponse.success("Language statistics", overview.getTopLanguages()));
    }

    @PostMapping("/recalculate")
    @Operation(summary = "Recalculate analytics", description = "Trigger recalculation of analytics for last N days")
    public ResponseEntity<ApiResponse<String>> recalculateAnalytics(
            @RequestParam(defaultValue = "30") int days,
            Authentication authentication) {
        
        String username = authentication.getName();
        analyticsService.recalculateAnalytics(username, days);
        
        return ResponseEntity.ok(ApiResponse.success(
            "Analytics recalculated for last " + days + " days", null));
    }
}
