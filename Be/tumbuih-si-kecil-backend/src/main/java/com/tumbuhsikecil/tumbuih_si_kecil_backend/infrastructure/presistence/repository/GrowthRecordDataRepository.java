package com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.repository;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.entity.GrowthRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface GrowthRecordDataRepository extends JpaRepository<GrowthRecordEntity, UUID> {
    List<GrowthRecordEntity> findByChildIdOrderByMeasurementDateAsc(UUID childId);
}
