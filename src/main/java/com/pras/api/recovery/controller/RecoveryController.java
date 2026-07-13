package com.pras.api.recovery.controller;

import com.pras.api.client.dto.UpdatePasswordRequest;
import com.pras.api.client.dto.UpdatePasswordResponse;
import com.pras.api.client.dto.VerifyUserRequest;
import com.pras.api.client.dto.VerifyUserResponse;
import com.pras.api.client.entity.Client;
import com.pras.api.common.exception.BadRequestException;
import com.pras.api.common.util.OtpGenerator;
import com.pras.api.common.util.ResponseUtil;
import com.pras.api.email.EmailService;
import com.pras.api.enums.RecoveryStatus;
import com.pras.api.recovery.dto.*;
import com.pras.api.recovery.entity.RecoveryRequest;
import com.pras.api.recovery.repository.RecoveryRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/recovery")
@RequiredArgsConstructor
public class RecoveryController {

    private final RecoveryRepository recoveryRepository;
    private final OtpGenerator otpGenerator;
    private final RestClient restClient;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    private static final String VERIFY_ENDPOINT =
            "/api/client-api/verify-user";
    private static final String UPDATE_PASSWORD_ENDPOINT =
            "/api/client-api/update-password";

    @PostMapping("/request")
    public Object requestRecovery(
            @Valid @RequestBody RecoveryRequestDto request,
            Authentication authentication
    ) {

        if (authentication == null) {
            throw new BadRequestException("Invalid API Key.");
        }

        Client client = (Client) authentication.getPrincipal();

        System.out.println("========== CLIENT ==========");
        System.out.println(client.getBaseUrl());
        System.out.println(client.getApiKey());
        System.out.println(request.getIdentifier());

        VerifyUserResponse verifyResponse =
                restClient.post()

                        .uri(client.getBaseUrl() + VERIFY_ENDPOINT)

                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "ApiKey " + client.getApiKey()
                        )

                        .contentType(MediaType.APPLICATION_JSON)

                        .body(
                                VerifyUserRequest.builder()
                                        .identifier(request.getIdentifier())
                                        .build()
                        )

                        .retrieve()

                        .body(VerifyUserResponse.class);

        System.out.println("========== RESPONSE ==========");
        System.out.println(verifyResponse);

        if (verifyResponse == null || !verifyResponse.isSuccess()) {

            throw new BadRequestException("User not found.");

        }

        String otp = otpGenerator.generate();

        RecoveryRequest recovery = RecoveryRequest.builder()

                .client(client)

                .identifier(request.getIdentifier())

                .userId(verifyResponse.getUserId())

                .otp(passwordEncoder.encode(otp))

                .status(RecoveryStatus.PENDING)

                .expiresAt(LocalDateTime.now().plusMinutes(10))

                .build();

        recoveryRepository.save(recovery);

        emailService.sendOtp(

                verifyResponse.getEmail(),

                otp

        );

        return ResponseUtil.ok(

                "OTP sent successfully."

        );

    }

    @PostMapping("/verify-otp")
    public Object verifyOtp(

            @Valid @RequestBody VerifyOtpRequest request,

            Authentication authentication

    ) {

        if (authentication == null) {

            throw new BadRequestException("Invalid API Key.");

        }

        Client client = (Client) authentication.getPrincipal();

        RecoveryRequest recovery = recoveryRepository

                .findTopByClientAndIdentifierOrderByCreatedAtDesc(

                        client,

                        request.getIdentifier()

                )

                .orElseThrow(() ->

                        new BadRequestException("Recovery request not found.")

                );

        if (recovery.getStatus() != RecoveryStatus.PENDING) {

            throw new BadRequestException(

                    "Recovery request already used."

            );

        }

        if (LocalDateTime.now().isAfter(recovery.getExpiresAt())) {

            recovery.setStatus(RecoveryStatus.EXPIRED);

            recoveryRepository.save(recovery);

            throw new BadRequestException(

                    "OTP has expired."

            );

        }

        if (!passwordEncoder.matches(

                request.getOtp(),

                recovery.getOtp()

        )) {

            throw new BadRequestException(

                    "Invalid OTP."

            );

        }

        recovery.setStatus(RecoveryStatus.VERIFIED);

        recoveryRepository.save(recovery);

        return ResponseUtil.ok(

                "OTP verified successfully."

        );

    }

    @PostMapping("/reset-password")
    public Object resetPassword(

            @Valid @RequestBody ResetPasswordRequest request,

            Authentication authentication

    ) {

        if (authentication == null) {
            throw new BadRequestException("Invalid API Key.");
        }

        Client client = (Client) authentication.getPrincipal();

        RecoveryRequest recovery = recoveryRepository

                .findTopByClientAndIdentifierOrderByCreatedAtDesc(
                        client,
                        request.getIdentifier()
                )

                .orElseThrow(() ->
                        new BadRequestException("Recovery request not found.")
                );

        if (recovery.getStatus() != RecoveryStatus.VERIFIED) {
            throw new BadRequestException(
                    "OTP verification required."
            );
        }

        UpdatePasswordResponse response = restClient.post()

                .uri(client.getBaseUrl() + UPDATE_PASSWORD_ENDPOINT)

                .header(
                        HttpHeaders.AUTHORIZATION,
                        "ApiKey " + client.getApiKey()
                )

                .contentType(MediaType.APPLICATION_JSON)

                .body(

                        UpdatePasswordRequest.builder()

                                .userId(recovery.getUserId())

                                .password(request.getNewPassword())

                                .build()

                )

                .retrieve()

                .body(UpdatePasswordResponse.class);

        if (response == null || !response.isSuccess()) {

            throw new BadRequestException(
                    "Unable to update password."
            );

        }

        recovery.setStatus(RecoveryStatus.COMPLETED);

        recovery.setVerifiedAt(LocalDateTime.now());

        recoveryRepository.save(recovery);

        return ResponseUtil.ok(
                "Password reset successfully."
        );

    }

    @GetMapping("/admin/requests/statistics")
    public Object statistics() {

        RecoveryStatisticsResponse response = RecoveryStatisticsResponse.builder()

                .total(recoveryRepository.count())

                .pending(recoveryRepository.countByStatus(RecoveryStatus.PENDING))

                .verified(recoveryRepository.countByStatus(RecoveryStatus.VERIFIED))

                .completed(recoveryRepository.countByStatus(RecoveryStatus.COMPLETED))

                .expired(recoveryRepository.countByStatus(RecoveryStatus.EXPIRED))

                .build();

        return ResponseUtil.ok(

                "Statistics retrieved successfully.",

                response

        );

    }

    @GetMapping("/admin/requests")
    public Object getAll() {

        var response = recoveryRepository

                .findAllByOrderByCreatedAtDesc()

                .stream()

                .map(recovery ->

                        RecoveryResponse.builder()

                                .id(recovery.getId())

                                .client(recovery.getClient().getName())

                                .identifier(recovery.getIdentifier())

                                .status(recovery.getStatus())

                                .createdAt(recovery.getCreatedAt())

                                .build()

                )

                .toList();

        return ResponseUtil.ok(

                "Recovery requests retrieved successfully.",

                response

        );

    }

    @GetMapping("/admin/requests/{id}")
    public Object getById(

            @PathVariable java.util.UUID id

    ) {

        RecoveryRequest recovery = recoveryRepository.findById(id)

                .orElseThrow(() ->

                        new BadRequestException(

                                "Recovery request not found."

                        )

                );

        RecoveryDetailsResponse response = RecoveryDetailsResponse.builder()

                .id(recovery.getId())

                .client(recovery.getClient().getName())

                .identifier(recovery.getIdentifier())

                .status(recovery.getStatus())

                .createdAt(recovery.getCreatedAt())

                .verifiedAt(recovery.getVerifiedAt())

                .expiresAt(recovery.getExpiresAt())

                .build();

        return ResponseUtil.ok(

                "Recovery request retrieved successfully.",

                response

        );

    }
}