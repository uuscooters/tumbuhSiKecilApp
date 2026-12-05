package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto;

import java.util.UUID;

public record AuthTokenResponse(
        String token,
        String tokenType,
        UUID userId,
        String email,
        String fullName,
        boolean isPremium
) {
    public static AuthTokenResponse of(String token, UUID userId, String email, String fullName, boolean isPremium) {
        return new AuthTokenResponse(token, "Bearer",  userId, email, fullName, isPremium);
    }
}
