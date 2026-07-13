package com.pras.api.dashboard;

import com.pras.api.client.repository.ClientRepository;
import com.pras.api.enums.RecoveryStatus;
import com.pras.api.enums.Status;
import com.pras.api.recovery.entity.RecoveryRequest;
import com.pras.api.recovery.repository.RecoveryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ClientRepository clientRepository;

    private final RecoveryRepository recoveryRepository;

    public DashboardResponse getDashboard() {

        long totalClients =
                clientRepository.count();

        long activeClients =
                clientRepository.countByStatus(Status.ACTIVE);

        long inactiveClients =
                clientRepository.countByStatus(Status.INACTIVE);

        long totalRecoveries =
                recoveryRepository.count();

        long pendingRecoveries =
                recoveryRepository.countByStatus(RecoveryStatus.PENDING);

        long completedRecoveries =
                recoveryRepository.countByStatus(RecoveryStatus.COMPLETED);

        long expiredRecoveries =
                recoveryRepository.countByStatus(RecoveryStatus.EXPIRED);

        double successRate = totalRecoveries == 0
                ? 0
                : (completedRecoveries * 100.0) / totalRecoveries;

        List<RecoveryChartItem> chart =
                buildChart();

        List<RecentRecoveryResponse> recentRecoveries =

                recoveryRepository

                        .findTop5ByOrderByCreatedAtDesc()

                        .stream()

                        .map(recovery ->

                                RecentRecoveryResponse.builder()

                                        .id(recovery.getId())

                                        .client(recovery.getClient().getName())

                                        .identifier(recovery.getIdentifier())

                                        .status(recovery.getStatus())

                                        .createdAt(recovery.getCreatedAt())

                                        .build()

                        )

                        .toList();

        List<TopClientResponse> topClients =

                recoveryRepository

                        .getTopClients()

                        .stream()

                        .limit(5)

                        .map((Object[] row) ->

                                TopClientResponse.builder()

                                        .client((String) row[0])

                                        .recoveries(((Number) row[1]).longValue())

                                        .build()

                        )

                        .toList();

        return DashboardResponse.builder()

                .totalClients(totalClients)

                .activeClients(activeClients)

                .inactiveClients(inactiveClients)

                .totalRecoveries(totalRecoveries)

                .pendingRecoveries(pendingRecoveries)

                .completedRecoveries(completedRecoveries)

                .expiredRecoveries(expiredRecoveries)

                .successRate(Math.round(successRate * 100.0) / 100.0)

                .last7Days(chart)

                .recentRecoveries(recentRecoveries)

                .topClients(topClients)

                .build();

    }

    private List<RecoveryChartItem> buildChart() {

        LocalDate today = LocalDate.now();

        LocalDateTime start =

                today.minusDays(6).atStartOfDay();

        List<RecoveryRequest> requests =

                recoveryRepository.findAllByCreatedAtAfter(start);

        List<RecoveryChartItem> chart =

                new ArrayList<>();

        for (int i = 6; i >= 0; i--) {

            LocalDate day =

                    today.minusDays(i);

            long count =

                    requests.stream()

                            .filter(request ->

                                    request.getCreatedAt()

                                            .toLocalDate()

                                            .equals(day)

                            )

                            .count();

            chart.add(

                    RecoveryChartItem.builder()

                            .day(shortName(day.getDayOfWeek()))

                            .count(count)

                            .build()

            );

        }

        return chart;

    }

    private String shortName(DayOfWeek day) {

        return switch (day) {

            case MONDAY -> "Mon";

            case TUESDAY -> "Tue";

            case WEDNESDAY -> "Wed";

            case THURSDAY -> "Thu";

            case FRIDAY -> "Fri";

            case SATURDAY -> "Sat";

            default -> "Sun";

        };

    }

}