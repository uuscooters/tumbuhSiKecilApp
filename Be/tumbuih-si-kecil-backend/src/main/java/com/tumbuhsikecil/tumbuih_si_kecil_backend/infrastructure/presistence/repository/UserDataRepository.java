package com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.repository;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserDataRepository extends JpaRepository<UserEntity, UUID> {
    Optional<UserEntity> findByEmail(String email);
    boolean existsByEmail(String email);
}
