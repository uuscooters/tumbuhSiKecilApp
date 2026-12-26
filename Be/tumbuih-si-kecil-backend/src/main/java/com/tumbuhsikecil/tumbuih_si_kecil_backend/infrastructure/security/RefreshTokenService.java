package com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.security;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.port.RefreshTokenPort;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.RefreshToken;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class RefreshTokenService implements RefreshTokenPort {

    private static final int TOKEN_BYTE_LENGTH = 32;

    private final RefreshTokenRepository refreshTokenRepository;
    private final Clock clock;
    private final long refreshTokenExpirationSeconds;
    private final TransactionTemplate requiresNewTransactionTemplate;
    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            Clock clock,
            PlatformTransactionManager transactionManager,
            @Value("${jwt.refresh-token-expiration-seconds:2592000}") long refreshTokenExpirationSeconds
    ) {
        if (refreshTokenExpirationSeconds <= 0) {
            throw new IllegalStateException("Masa berlaku refresh token harus lebih dari 0 detik.");
        }
        this.refreshTokenRepository = refreshTokenRepository;
        this.clock = clock;
        this.refreshTokenExpirationSeconds = refreshTokenExpirationSeconds;

        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        this.requiresNewTransactionTemplate = template;
    }

    @Override
    public String issueRefreshToken(UUID userId) {
        byte[] randomBytes = new byte[TOKEN_BYTE_LENGTH];
        secureRandom.nextBytes(randomBytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);

        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime expiresAt = now.plusSeconds(refreshTokenExpirationSeconds);
        RefreshToken refreshToken = RefreshToken.create(userId, hashToken(rawToken), now, expiresAt);
        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    @Override
    public String hashToken(String rawRefreshToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(rawRefreshToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 tidak tersedia pada JVM", ex);
        }
    }

    @Override
    public void revokeAllActiveSessionsInNewTransaction(UUID userId) {
        requiresNewTransactionTemplate.executeWithoutResult(
                status -> refreshTokenRepository.revokeAllActiveByUserId(userId)
        );
    }
}
