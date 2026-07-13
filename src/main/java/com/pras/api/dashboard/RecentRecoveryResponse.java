package com.pras.api.dashboard;

import com.pras.api.enums.RecoveryStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class RecentRecoveryResponse {

    private UUID id;

    private String client;

    private String identifier;

    private RecoveryStatus status;

    private LocalDateTime createdAt;

}