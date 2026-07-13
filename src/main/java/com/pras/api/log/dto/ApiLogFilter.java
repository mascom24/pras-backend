package com.pras.api.log.dto;

import com.pras.api.client.entity.Client;
import com.pras.api.client.repository.ClientRepository;
import com.pras.api.log.entity.ApiLog;
import com.pras.api.log.repository.ApiLogRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class ApiLogFilter extends OncePerRequestFilter {

    private final ApiLogRepository repository;

    private final ClientRepository clientRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        long start = System.currentTimeMillis();

        filterChain.doFilter(request, response);

        long end = System.currentTimeMillis();

        String authorization = request.getHeader("Authorization");

        String apiKey = null;

        Client client = null;

        if (authorization != null &&
                authorization.startsWith("ApiKey ")) {

            apiKey = authorization.substring(7);

            client = clientRepository

                    .findByApiKey(apiKey)

                    .orElse(null);

        }

        ApiLog log = ApiLog.builder()

                .method(request.getMethod())

                .endpoint(request.getRequestURI())

                .client(client)

                .status(response.getStatus())

                .responseTime(end - start)

                .ipAddress(request.getRemoteAddr())

                .userAgent(request.getHeader("User-Agent"))

                .apiKey(apiKey)

                .build();

        repository.save(log);

    }

}