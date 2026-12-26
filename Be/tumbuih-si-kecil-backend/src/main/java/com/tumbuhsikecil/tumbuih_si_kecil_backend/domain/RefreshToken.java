package com.tumbuhsikecil.tumbuih_si_kecil_backend.domain;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
public class RefreshToken {
    private UUID id;
    private UUID userId;
    private String tokenHash;
    private LocalDateTime expiresAt;
    private boolean revoked;
    private LocalDateTime createdAt;

    public static RefreshToken create(UUID userId, String tokenHash, LocalDateTime createdAt, LocalDateTime expiresAt) {
        return new RefreshToken(UUID.randomUUID(), userId, tokenHash, expiresAt, false, createdAt);
    }

    public boolean isExpiredAt(LocalDateTime referenceTime) {
        return !expiresAt.isAfter(referenceTime);
    }
}
