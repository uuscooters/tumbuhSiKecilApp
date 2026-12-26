package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto;

import java.util.UUID;

public record AuthTokenResponse(
        String accessToken,
        String refreshToken,
        String token,
        String tokenType,
        long expiresInSeconds,
        UUID userId,
        String email,
        String fullName,
        boolean isPremium
) {
    public static AuthTokenResponse of(
            String accessToken,
            String refreshToken,
            long expiresInSeconds,
            UUID userId,
            String email,
            String fullName,
            boolean isPremium
    ) {
        return new AuthTokenResponse(
                accessToken,
                refreshToken,
                accessToken,
                "Bearer",
                expiresInSeconds,
                userId,
                email,
                fullName,
                isPremium
        );
    }
}
