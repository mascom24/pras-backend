package com.pras.api.dashboard;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {

    private long totalClients;

    private long activeClients;

    private long inactiveClients;

    private long totalRecoveries;

    private long pendingRecoveries;

    private long completedRecoveries;

    private long expiredRecoveries;

    private double successRate;

    private List<RecoveryChartItem> last7Days;

    private List<RecentRecoveryResponse> recentRecoveries;

    private List<TopClientResponse> topClients;

}