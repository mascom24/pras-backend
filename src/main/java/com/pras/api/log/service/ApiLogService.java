package com.pras.api.log.service;

import com.pras.api.common.exception.ResourceNotFoundException;
import com.pras.api.log.dto.ApiLogDetailsResponse;
import com.pras.api.log.dto.ApiLogResponse;
import com.pras.api.log.dto.ApiLogStatisticsResponse;
import com.pras.api.log.entity.ApiLog;
import com.pras.api.log.repository.ApiLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ApiLogService {

    private final ApiLogRepository repository;

    public List<ApiLogResponse> getAll() {

        return repository.findAllByOrderByCreatedAtDesc()

                .stream()

                .map(this::toResponse)

                .toList();

    }

    public ApiLogDetailsResponse getDetails(UUID id) {

        ApiLog log = repository.findById(id)

                .orElseThrow(() ->

                        new ResourceNotFoundException(

                                "Log not found."

                        )

                );

        return ApiLogDetailsResponse.builder()

                .id(log.getId())

                .endpoint(log.getEndpoint())

                .method(log.getMethod())

                .client(

                        log.getClient() == null

                                ? "Admin"

                                : log.getClient().getName()

                )

                .status(log.getStatus())

                .responseTime(log.getResponseTime())

                .ipAddress(log.getIpAddress())

                .userAgent(log.getUserAgent())

                .apiKey(log.getApiKey())

                .createdAt(log.getCreatedAt())

                .build();

    }

    public ApiLogStatisticsResponse statistics() {

        long total = repository.count();

        long success = repository.countByStatusBetween(200, 299);

        long failed = repository.countByStatusGreaterThanEqual(400);

        double average = repository.findAll()

                .stream()

                .mapToLong(ApiLog::getResponseTime)

                .average()

                .orElse(0);

        return ApiLogStatisticsResponse.builder()

                .totalRequests(total)

                .successfulRequests(success)

                .failedRequests(failed)

                .averageResponseTime(

                        Math.round(average)

                )

                .build();

    }

    private ApiLogResponse toResponse(ApiLog log) {

        return ApiLogResponse.builder()

                .id(log.getId())

                .endpoint(log.getEndpoint())

                .method(log.getMethod())

                .client(

                        log.getClient() == null

                                ? "Admin"

                                : log.getClient().getName()

                )

                .status(log.getStatus())

                .responseTime(log.getResponseTime())

                .createdAt(log.getCreatedAt())

                .build();

    }

}