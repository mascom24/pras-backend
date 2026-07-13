package com.pras.api.common.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class ErrorResponse {

    private final int status;

    private final String error;

    private final String message;

    private final List<String> details;

    @Builder.Default
    private final LocalDateTime timestamp = LocalDateTime.now();

}