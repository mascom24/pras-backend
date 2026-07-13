package com.pras.api.log.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiLogStatisticsResponse {

    private long totalRequests;

    private long successfulRequests;

    private long failedRequests;

    private double averageResponseTime;

}