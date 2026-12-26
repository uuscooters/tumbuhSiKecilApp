package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.AuthTokenResponse;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.exception.InvalidCredentialsException;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.port.PasswordEncoderPort;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.port.RefreshTokenPort;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.port.TokenServicePort;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.User;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

public class LoginUserUseCase {
    private final UserRepository userRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final TokenServicePort tokenService;
    private final RefreshTokenPort refreshTokenPort;
    private final String timingMitigationHash;

    public LoginUserUseCase(
            UserRepository userRepository,
            PasswordEncoderPort passwordEncoder,
            TokenServicePort tokenService,
            RefreshTokenPort refreshTokenPort
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.refreshTokenPort = refreshTokenPort;
        this.timingMitigationHash = passwordEncoder.encode("timing-mitigation-placeholder-password");
    }

    @Transactional
    public AuthTokenResponse execute(String email, String rawPassword) {
        if (email == null || rawPassword == null) {
            throw new InvalidCredentialsException();
        }

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmail(normalizedEmail).orElse(null);

        if (user == null) {
            passwordEncoder.matches(rawPassword, timingMitigationHash);
            throw new InvalidCredentialsException();
        }

        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        String accessToken = tokenService.generateToken(user.getId(), user.getEmail());
        String refreshToken = refreshTokenPort.issueRefreshToken(user.getId());

        return AuthTokenResponse.of(
                accessToken,
                refreshToken,
                tokenService.getAccessTokenExpirationSeconds(),
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.isPremium()
        );
    }
}
