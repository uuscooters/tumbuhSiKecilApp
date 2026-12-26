package com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.security;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.RefreshTokenRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

@Component
public class RefreshTokenCleanupScheduler {

    private final RefreshTokenRepository refreshTokenRepository;
    private final Clock clock;

    public RefreshTokenCleanupScheduler(RefreshTokenRepository refreshTokenRepository, Clock clock) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.clock = clock;
    }

    @Scheduled(
            initialDelayString = "${jwt.refresh-token-cleanup-interval-ms:3600000}",
            fixedDelayString = "${jwt.refresh-token-cleanup-interval-ms:3600000}"
    )
    @Transactional
    public void purgeExpiredTokens() {
        refreshTokenRepository.deleteExpiredAtOrBefore(LocalDateTime.now(clock));
    }
}
