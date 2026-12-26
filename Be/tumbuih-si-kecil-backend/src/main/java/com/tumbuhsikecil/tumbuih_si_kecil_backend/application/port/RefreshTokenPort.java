package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.port;

import java.util.UUID;

public interface RefreshTokenPort {
    String issueRefreshToken(UUID userId);
    String hashToken(String rawRefreshToken);
    void revokeAllActiveSessionsInNewTransaction(UUID userId);
}
