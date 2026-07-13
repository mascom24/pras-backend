package com.pras.api.dashboard;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RecoveryChartItem {

    private String day;

    private long count;

}