package com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.RefreshToken;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository {
    RefreshToken save(RefreshToken refreshToken);
    Optional<RefreshToken> findByTokenHash(String tokenHash);
    int revokeAllActiveByUserId(UUID userId);
    int deleteExpiredAtOrBefore(LocalDateTime cutoff);
}
