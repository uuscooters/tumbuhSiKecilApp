package com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.repository;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.entity.ChildEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChildDataRepository extends JpaRepository<ChildEntity, UUID> {
    List<ChildEntity> findByUserId(UUID userID);
    Optional<ChildEntity> findByIdAndUserId(UUID id, UUID userID);
}
