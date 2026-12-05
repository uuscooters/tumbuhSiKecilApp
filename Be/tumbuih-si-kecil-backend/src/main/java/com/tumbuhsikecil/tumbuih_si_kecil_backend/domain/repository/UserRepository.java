package com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(UUID id);
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
