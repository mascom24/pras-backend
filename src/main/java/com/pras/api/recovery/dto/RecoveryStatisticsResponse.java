package com.pras.api.recovery.dto;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class RecoveryStatisticsResponse {

    private long total;

    private long pending;

    private long verified;

    private long completed;

    private long expired;

}
