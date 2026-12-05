package com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.controller;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.User;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.UserRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("api/v1/subscriptions")
public class SubscriptionController {

    private final UserRepository userRepository;

    public SubscriptionController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping("/upgrade")
    public ResponseEntity<ApiResponse<String>> upgradeToPremium(@AuthenticationPrincipal String userIdString) {
        UUID userId = UUID.fromString(userIdString);
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setPremium(true);
        userRepository.save(user);

        return ResponseEntity.ok(ApiResponse.ok("Selamat! Akun anda telah berhasil di Upgrade ke VIP", "PREMIUM_ACTIVE"));
    }
}
