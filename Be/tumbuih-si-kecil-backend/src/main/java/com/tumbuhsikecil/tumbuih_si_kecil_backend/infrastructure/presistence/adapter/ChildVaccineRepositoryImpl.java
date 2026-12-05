package com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.adapter;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.ChildVaccineSchedule;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.ChildVaccineRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.entity.ChildVaccineScheduleEntity;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.repository.ChildVaccineDataRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ChildVaccineRepositoryImpl implements ChildVaccineRepository {

    private final ChildVaccineDataRepository repository;

    public ChildVaccineRepositoryImpl(ChildVaccineDataRepository repository) {
        this.repository = repository;
    }

    @Override
    public ChildVaccineSchedule save(ChildVaccineSchedule schedule) {
        ChildVaccineScheduleEntity saved = repository.save(toEntity(schedule));
        return toDomain(saved);
    }

    @Override
    public List<ChildVaccineSchedule> saveAll(List<ChildVaccineSchedule> schedules) {
        List<ChildVaccineScheduleEntity> entities = schedules.stream().map(this::toEntity).toList();
        return repository.saveAll(entities).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<ChildVaccineSchedule> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<ChildVaccineSchedule> findByChildIdOrderByDueDateAsc(UUID childId) {
        return repository.findByChildIdOrderByDueDateAsc(childId).stream()
                .map(this::toDomain)
                .toList();
    }

    private ChildVaccineScheduleEntity toEntity(ChildVaccineSchedule d) {
        return new ChildVaccineScheduleEntity(
                d.getId(),
                d.getChildId(),
                d.getVaccineName(),
                d.getRecommendedAgeInMonths(),
                d.getDueDate(),
                d.getAdministeredDate(),
                d.getStatus(),
                d.getClinicName(),
                d.getBatchNumber(),
                d.getNotes()
        );
    }
    private ChildVaccineSchedule toDomain(ChildVaccineScheduleEntity e) {
        return new ChildVaccineSchedule(
                e.getId(),
                e.getChildId(),
                e.getVaccineName(),
                e.getRecommendedAgeInMonths(),
                e.getDueDate(),
                e.getAdministeredDate(),
                e.getStatus(),
                e.getClinicName(),
                e.getBatchNumber(),
                e.getNotes()
        );
    }
}
