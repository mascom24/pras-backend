package com.pras.api.security;

import com.pras.api.client.entity.Client;
import com.pras.api.client.repository.ClientRepository;
import com.pras.api.enums.Status;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ApiKeyAuthenticationFilter.class);

    private static final String PREFIX = "ApiKey ";

    private final ClientRepository clientRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String path = request.getServletPath();

        /*
         * API Key authentication only applies to recovery endpoints.
         * JWT endpoints (/auth/**) and admin endpoints are ignored.
         */
        if (!path.startsWith("/recovery")) {

            filterChain.doFilter(request, response);

            return;

        }

        try {

            LOGGER.info("========== API KEY FILTER ==========");
            LOGGER.info("Request Path : {}", path);

            String authorization =
                    request.getHeader(HttpHeaders.AUTHORIZATION);

            LOGGER.info("Authorization Header : {}", authorization);

            if (authorization == null ||
                    !authorization.startsWith(PREFIX)) {

                LOGGER.warn("No ApiKey header found.");

                filterChain.doFilter(request, response);

                return;

            }

            String apiKey =
                    authorization.substring(PREFIX.length()).trim();

            LOGGER.info("API Key : {}", apiKey);

            Optional<Client> client =
                    clientRepository.findByApiKey(apiKey);

            LOGGER.info("Client Found : {}", client.isPresent());

            if (client.isEmpty()) {

                LOGGER.warn("API Key not registered.");

                filterChain.doFilter(request, response);

                return;

            }

            if (client.get().getStatus() != Status.ACTIVE) {

                LOGGER.warn("Client is inactive.");

                filterChain.doFilter(request, response);

                return;

            }

            if (SecurityContextHolder.getContext().getAuthentication() == null) {

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(

                                client.get(),

                                null,

                                AuthorityUtils.NO_AUTHORITIES

                        );

                SecurityContextHolder
                        .getContext()
                        .setAuthentication(authentication);

                LOGGER.info("Authenticated Client : {}",
                        client.get().getName());

            }

        }

        catch (Exception ex) {

            LOGGER.error("API Key authentication failed.", ex);

        }

        filterChain.doFilter(request, response);

    }

}