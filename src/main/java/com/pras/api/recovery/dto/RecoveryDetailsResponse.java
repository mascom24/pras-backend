package com.pras.api.recovery.dto;

import com.pras.api.enums.RecoveryStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Getter
public class RecoveryDetailsResponse {

    private UUID id;

    private String client;

    private String identifier;

    private RecoveryStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime verifiedAt;

    private LocalDateTime expiresAt;

}
