package com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.ChildVaccineSchedule;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChildVaccineRepository {

    ChildVaccineSchedule save(ChildVaccineSchedule schedule);
    List<ChildVaccineSchedule> saveAll(List<ChildVaccineSchedule> schedules);
    Optional<ChildVaccineSchedule> findById(UUID id);
    List<ChildVaccineSchedule> findByChildIdOrderByDueDateAsc(UUID childId);
}
