package com.devmetrics.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LanguageStatsDTO {
    private String language;
    private Long bytesCount;
    private Double percentage;
    private Integer repositoryCount;
}
