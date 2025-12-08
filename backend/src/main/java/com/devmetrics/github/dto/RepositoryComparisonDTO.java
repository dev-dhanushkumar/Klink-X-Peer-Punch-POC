package com.devmetrics.github.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepositoryComparisonDTO {
    private RepositoryActivityDTO repository1;
    private RepositoryActivityDTO repository2;
    
    // Comparison metrics
    private String moreActiveRepository;
    private Integer commitDifference;
    private Integer prDifference;
    private Integer issueDifference;
    private String recommendation;
}
