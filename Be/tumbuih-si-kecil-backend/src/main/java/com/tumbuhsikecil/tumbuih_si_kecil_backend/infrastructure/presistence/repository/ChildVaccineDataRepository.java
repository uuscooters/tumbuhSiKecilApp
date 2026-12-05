package com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.repository;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.entity.ChildVaccineScheduleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChildVaccineDataRepository extends JpaRepository<ChildVaccineScheduleEntity, UUID> {
    List<ChildVaccineScheduleEntity> findByChildIdOrderByDueDateAsc(UUID childId);
}
