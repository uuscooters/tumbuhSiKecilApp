package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.port.RefreshTokenPort;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.RefreshTokenRepository;
import org.springframework.transaction.annotation.Transactional;

public class LogoutUserUseCase {

    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenPort refreshTokenPort;

    public LogoutUserUseCase(
            RefreshTokenRepository refreshTokenRepository,
            RefreshTokenPort refreshTokenPort
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenPort = refreshTokenPort;
    }

    @Transactional
    public void execute(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new IllegalArgumentException("Refresh token wajib diisi");
        }
        String tokenHash = refreshTokenPort.hashToken(rawRefreshToken.trim());
        refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(storedToken -> {
            if (!storedToken.isRevoked()) {
                storedToken.setRevoked(true);
                refreshTokenRepository.save(storedToken);
            }
        });
    }
}
