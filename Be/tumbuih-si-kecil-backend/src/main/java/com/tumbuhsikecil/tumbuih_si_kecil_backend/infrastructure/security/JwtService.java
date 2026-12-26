package com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.security;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.port.TokenServicePort;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Service
public class JwtService implements TokenServicePort {

    private final SecretKey key;
    private final long accessTokenExpirationSeconds;

    public JwtService(
            @Value("${jwt.secret}") String secretString,
            @Value("${jwt.access-token-expiration-seconds:900}") long accessTokenExpirationSeconds
    ) {
        if (secretString == null
                || secretString.isBlank()
                || secretString.trim().getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("JWT_SECRET wajib diset dan minimal 32 byte acak.");
        }
        if (accessTokenExpirationSeconds <= 0) {
            throw new IllegalStateException("Masa berlaku JWT access token harus lebih dari 0 detik.");
        }
        this.key = Keys.hmacShaKeyFor(secretString.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpirationSeconds = accessTokenExpirationSeconds;
    }

    @Override
    public String generateToken(UUID userId, String email) {
        long nowMillis = System.currentTimeMillis();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(userId.toString())
                .claim("email", email)
                .issuedAt(new Date(nowMillis))
                .expiration(new Date(nowMillis + (accessTokenExpirationSeconds * 1000L)))
                .signWith(key)
                .compact();
    }

    @Override
    public long getAccessTokenExpirationSeconds() {
        return accessTokenExpirationSeconds;
    }

    public Optional<UUID> extractValidUserId(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        try {
            Claims claims = extractClaims(token);
            Date expiration = claims.getExpiration();
            if (expiration == null || !expiration.after(new Date())) {
                return Optional.empty();
            }
            String subject = claims.getSubject();
            if (subject == null || subject.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(UUID.fromString(subject));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public UUID extractUserId(String token) {
        Claims claims = extractClaims(token);
        return UUID.fromString(claims.getSubject());
    }

    public boolean isTokenValid(String token) {
        return extractValidUserId(token).isPresent();
    }

    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
