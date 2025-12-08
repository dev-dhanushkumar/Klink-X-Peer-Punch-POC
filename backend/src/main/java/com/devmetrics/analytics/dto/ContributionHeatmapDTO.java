package com.devmetrics.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContributionHeatmapDTO {
    private LocalDate date;
    private Integer commits;
    private Integer additions;
    private Integer deletions;
    private Integer level; // 0-4 for heatmap intensity
}
