package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.ChildVaccineResponse;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.CompleteVaccineCommand;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.ChildVaccineSchedule;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.ChildVaccineRepository;

public class CompleteVaccineUseCase {
    private final ChildVaccineRepository childVaccineRepository;

    public CompleteVaccineUseCase(ChildVaccineRepository childVaccineRepository) {
        this.childVaccineRepository = childVaccineRepository;
    }

    public ChildVaccineResponse execute(CompleteVaccineCommand command){
        ChildVaccineSchedule schedule = childVaccineRepository.findById(command.scheduleId())
                .orElseThrow(() -> new RuntimeException("Jadwal vaksin tidak ditemukan"));

        schedule.markAsCompleted(
                command.administeredDate(),
                command.clinicName(),
                command.batchNumber(),
                command.notes()
        );

        ChildVaccineSchedule saved = childVaccineRepository.save(schedule);
        return ChildVaccineResponse.fromDomain(saved);
    }
}
