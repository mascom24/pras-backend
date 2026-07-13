package com.pras.api.auth.controller;

import com.pras.api.auth.dto.LoginRequest;
import com.pras.api.auth.dto.LoginResponse;
import com.pras.api.auth.repository.AdminRepository;
import com.pras.api.common.exception.BadRequestException;
import com.pras.api.common.util.ResponseUtil;
import com.pras.api.security.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;

    private final AdminRepository adminRepository;

    private final JwtService jwtService;

    @PostMapping("/login")
    public Object login(
            @Valid @RequestBody LoginRequest request
    ) {

        authenticationManager.authenticate(

                new UsernamePasswordAuthenticationToken(

                        request.getEmail(),

                        request.getPassword()

                )

        );

        var admin = adminRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new BadRequestException("Invalid email or password."));

        LoginResponse response = LoginResponse.builder()

                .accessToken(

                        jwtService.generateAccessToken(

                                admin.getEmail(),

                                admin.getRole().name()

                        )

                )

                .refreshToken(

                        jwtService.generateRefreshToken(

                                admin.getEmail()

                        )

                )

                .tokenType("Bearer")

                .build();

        return ResponseUtil.ok(
                "Login successful.",
                response
        );

    }

}