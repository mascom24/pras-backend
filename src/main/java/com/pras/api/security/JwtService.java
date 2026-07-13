package com.pras.api.security;

import com.pras.api.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecurityException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
public class JwtService {

    private static final Logger LOGGER = LoggerFactory.getLogger(JwtService.class);

    private final JwtProperties jwtProperties;

    private SecretKey secretKey;

    @PostConstruct
    public void init() {
        this.secretKey = Keys.hmacShaKeyFor(
                jwtProperties.secret().getBytes(StandardCharsets.UTF_8)
        );
    }

    public String generateAccessToken(String email, String role) {

        return buildToken(
                email,
                Map.of(
                        "role", role,
                        "type", "ACCESS"
                ),
                jwtProperties.accessTokenExpiration()
        );
    }

    public String generateRefreshToken(String email) {

        return buildToken(
                email,
                Map.of(
                        "type", "REFRESH"
                ),
                jwtProperties.refreshTokenExpiration()
        );
    }

    private String buildToken(
            String subject,
            Map<String, Object> claims,
            long expiration
    ) {

        return Jwts.builder()
                .subject(subject)
                .claims(claims)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(secretKey)
                .compact();

    }

    public String extractUsername(String token) {

        return extractClaim(token, Claims::getSubject);

    }

    public String extractRole(String token) {

        return extractClaim(token, claims -> claims.get("role", String.class));

    }

    public String extractTokenType(String token) {

        return extractClaim(token, claims -> claims.get("type", String.class));

    }

    public boolean isAccessToken(String token) {

        return "ACCESS".equals(extractTokenType(token));

    }

    public boolean isRefreshToken(String token) {

        return "REFRESH".equals(extractTokenType(token));

    }

    public boolean isTokenValid(String token, String email) {

        try {

            return email.equals(extractUsername(token))
                    && !isTokenExpired(token);

        } catch (ExpiredJwtException ex) {

            LOGGER.warn("Expired JWT Token.");

        } catch (UnsupportedJwtException ex) {

            LOGGER.warn("Unsupported JWT Token.");

        } catch (MalformedJwtException ex) {

            LOGGER.warn("Malformed JWT Token.");

        } catch (SecurityException ex) {

            LOGGER.warn("Invalid JWT Signature.");

        } catch (IllegalArgumentException ex) {

            LOGGER.warn("JWT Token is empty.");

        } catch (JwtException ex) {

            LOGGER.warn("Invalid JWT Token.");

        }

        return false;

    }

    public boolean isTokenExpired(String token) {

        return extractExpiration(token).before(new Date());

    }

    private Date extractExpiration(String token) {

        return extractClaim(token, Claims::getExpiration);

    }

    public <T> T extractClaim(
            String token,
            Function<Claims, T> resolver
    ) {

        return resolver.apply(extractAllClaims(token));

    }

    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

    }

    public Optional<String> extractUsernameSafely(String token) {

        try {
            return Optional.ofNullable(extractUsername(token));
        } catch (JwtException | IllegalArgumentException ex) {
            LOGGER.debug("Unable to extract username from JWT: {}", ex.getMessage());
            return Optional.empty();
        }

    }

}