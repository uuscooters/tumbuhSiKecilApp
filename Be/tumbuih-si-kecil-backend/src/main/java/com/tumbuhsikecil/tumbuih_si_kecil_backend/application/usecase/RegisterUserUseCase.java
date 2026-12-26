package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.AuthTokenResponse;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.RegisterUserCommand;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.exception.DuplicateResourceException;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.port.PasswordEncoderPort;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.port.RefreshTokenPort;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.port.TokenServicePort;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.User;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

public class RegisterUserUseCase {
    private final UserRepository userRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final TokenServicePort tokenService;
    private final RefreshTokenPort refreshTokenPort;

    public RegisterUserUseCase(
            UserRepository userRepository,
            PasswordEncoderPort passwordEncoder,
            TokenServicePort tokenService,
            RefreshTokenPort refreshTokenPort
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.refreshTokenPort = refreshTokenPort;
    }

    @Transactional
    public AuthTokenResponse execute(RegisterUserCommand command) {
        String normalizedEmail = command.email().trim().toLowerCase(Locale.ROOT);
        if (command.password() == null || command.password().length() < 8) {
            throw new IllegalArgumentException("Password minimal 8 karakter");
        }

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Email sudah terdaftar");
        }

        String hashedPassword = passwordEncoder.encode(command.password());
        User user = User.create(normalizedEmail, hashedPassword, command.fullName().trim());
        User savedUser = userRepository.save(user);

        String accessToken = tokenService.generateToken(savedUser.getId(), savedUser.getEmail());
        String refreshToken = refreshTokenPort.issueRefreshToken(savedUser.getId());

        return AuthTokenResponse.of(
                accessToken,
                refreshToken,
                tokenService.getAccessTokenExpirationSeconds(),
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getFullName(),
                savedUser.isPremium()
        );
    }
}
