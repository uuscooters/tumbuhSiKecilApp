package com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.GrowthRecord;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GrowthRecordRepository {
    GrowthRecord save(GrowthRecord record);
    Optional<GrowthRecord> findById(UUID id);
    List<GrowthRecord> findByChildIdOrderByMeasurementDateAsc(UUID childId);
    void deleteById(UUID id);
}
