package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.port;

import java.util.UUID;

public interface TokenServicePort {
    String generateToken(UUID userId, String email);

    default long getAccessTokenExpirationSeconds() {
        return 900L;
    }
}
