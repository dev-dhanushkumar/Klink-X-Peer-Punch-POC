package com.devmetrics.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActiveHourDTO {
    private Integer hour; // 0-23
    private Integer commitCount;
    private Double percentage;
}
