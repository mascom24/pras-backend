package com.pras.api.log.repository;

import com.pras.api.log.entity.ApiLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ApiLogRepository
        extends JpaRepository<ApiLog, UUID> {

    List<ApiLog> findAllByOrderByCreatedAtDesc();

    List<ApiLog> findTop5ByOrderByCreatedAtDesc();

    long countByStatusBetween(int start, int end);

    long countByStatusGreaterThanEqual(int status);

}