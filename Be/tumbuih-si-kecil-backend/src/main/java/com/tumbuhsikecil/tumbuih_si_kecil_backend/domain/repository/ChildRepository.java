package com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.Child;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChildRepository {
    Child save(Child child);
    Optional<Child> findById(UUID id);
    Optional<Child> findByIdAndUserId(UUID id, UUID userId);
    List<Child> findByUserId(UUID userId);
    void deleteById(UUID id);

}
