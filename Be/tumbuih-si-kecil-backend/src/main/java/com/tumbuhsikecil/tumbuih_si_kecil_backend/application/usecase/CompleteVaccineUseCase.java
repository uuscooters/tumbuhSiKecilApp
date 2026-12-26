package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.ChildVaccineResponse;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.CompleteVaccineCommand;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.exception.ResourceNotFoundException;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.ChildVaccineSchedule;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.ChildRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.ChildVaccineRepository;
import org.springframework.transaction.annotation.Transactional;

public class CompleteVaccineUseCase {
    private final ChildRepository childRepository;
    private final ChildVaccineRepository childVaccineRepository;

    public CompleteVaccineUseCase(
            ChildRepository childRepository,
            ChildVaccineRepository childVaccineRepository
    ) {
        this.childRepository = childRepository;
        this.childVaccineRepository = childVaccineRepository;
    }

    @Transactional
    public ChildVaccineResponse execute(CompleteVaccineCommand command){
        ChildVaccineSchedule schedule = childVaccineRepository.findById(command.scheduleId())
                .orElseThrow(() -> new ResourceNotFoundException("Jadwal vaksin tidak ditemukan"));

        /*
         *  Jadwal hanya boleh di ubah pemilik anak nya; gagal  = 404 yang sama seperti jadwal tidak ada,
         *  agar scheduleId orang lain tidak bocor.
         */

        childRepository.findByIdAndUserId(schedule.getChildId(), command.userId())
                .orElseThrow(() -> new ResourceNotFoundException("Jadwal vaksin tidak ditemukan"));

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
