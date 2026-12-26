package com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.adapter;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.RefreshToken;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.RefreshTokenRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.entity.RefreshTokenEntity;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.repository.RefreshTokenDataRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Component
public class RefreshTokenRepositoryImpl implements RefreshTokenRepository {

    private final RefreshTokenDataRepository repository;

    public RefreshTokenRepositoryImpl(RefreshTokenDataRepository repository) {
        this.repository = repository;
    }

    @Override
    public RefreshToken save(RefreshToken refreshToken) {
        RefreshTokenEntity entity = new RefreshTokenEntity(
                refreshToken.getId(),
                refreshToken.getUserId(),
                refreshToken.getTokenHash(),
                refreshToken.getExpiresAt(),
                refreshToken.isRevoked(),
                refreshToken.getCreatedAt()
        );
        RefreshTokenEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<RefreshToken> findByTokenHash(String tokenHash) {
        return repository.findByTokenHash(tokenHash).map(this::toDomain);
    }

    @Override
    public int revokeAllActiveByUserId(UUID userId) {
        return repository.revokeAllActiveByUserId(userId);
    }

    @Override
    public int deleteExpiredAtOrBefore(LocalDateTime cutoff) {
        return repository.deleteExpiredAtOrBefore(cutoff);
    }

    private RefreshToken toDomain(RefreshTokenEntity entity) {
        return new RefreshToken(
                entity.getId(),
                entity.getUserId(),
                entity.getTokenHash(),
                entity.getExpiresAt(),
                Boolean.TRUE.equals(entity.getRevoked()),
                entity.getCreatedAt()
        );
    }
}
