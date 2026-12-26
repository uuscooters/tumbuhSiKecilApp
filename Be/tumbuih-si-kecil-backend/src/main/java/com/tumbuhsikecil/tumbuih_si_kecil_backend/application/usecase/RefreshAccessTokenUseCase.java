package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.AuthTokenResponse;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.exception.InvalidCredentialsException;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.port.RefreshTokenPort;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.port.TokenServicePort;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.RefreshToken;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.User;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.RefreshTokenRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

public class RefreshAccessTokenUseCase {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final TokenServicePort tokenService;
    private final RefreshTokenPort refreshTokenPort;
    private final Clock clock;

    public RefreshAccessTokenUseCase(
            RefreshTokenRepository refreshTokenRepository,
            UserRepository userRepository,
            TokenServicePort tokenService,
            RefreshTokenPort refreshTokenPort,
            Clock clock
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
        this.tokenService = tokenService;
        this.refreshTokenPort = refreshTokenPort;
        this.clock = clock;
    }

    @Transactional
    public AuthTokenResponse execute(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new InvalidCredentialsException("Refresh token tidak valid atau telah kedaluwarsa");
        }

        String tokenHash = refreshTokenPort.hashToken(rawRefreshToken.trim());
        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new InvalidCredentialsException("Refresh token tidak valid atau telah kedaluwarsa"));

        if (storedToken.isRevoked()) {
            refreshTokenPort.revokeAllActiveSessionsInNewTransaction(storedToken.getUserId());
            throw new InvalidCredentialsException("Refresh token tidak valid atau telah dicabut");
        }

        if (storedToken.isExpiredAt(LocalDateTime.now(clock))) {
            throw new InvalidCredentialsException("Refresh token tidak valid atau telah kedaluwarsa");
        }

        User user = userRepository.findById(storedToken.getUserId())
                .orElseThrow(() -> new InvalidCredentialsException("Refresh token tidak valid atau telah kedaluwarsa"));

        storedToken.setRevoked(true);
        refreshTokenRepository.save(storedToken);

        String newAccessToken = tokenService.generateToken(user.getId(), user.getEmail());
        String newRefreshToken = refreshTokenPort.issueRefreshToken(user.getId());

        return AuthTokenResponse.of(
                newAccessToken,
                newRefreshToken,
                tokenService.getAccessTokenExpirationSeconds(),
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.isPremium()
        );
    }
}
