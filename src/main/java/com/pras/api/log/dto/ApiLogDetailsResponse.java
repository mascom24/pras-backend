package com.pras.api.log.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiLogDetailsResponse {

    private UUID id;

    private String endpoint;

    private String method;

    private String client;

    private Integer status;

    private Long responseTime;

    private String ipAddress;

    private String userAgent;

    private String apiKey;

    private LocalDateTime createdAt;

}