package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.ChildVaccineResponse;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.ChildVaccineSchedule;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.ChildVaccineRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class GetChildVaccinesUseCase {
    private final ChildVaccineRepository childVaccineRepository;

    public GetChildVaccinesUseCase(
            ChildVaccineRepository childVaccineRepository
    ){
        this.childVaccineRepository = childVaccineRepository;
    }

    public List<ChildVaccineResponse> execute(UUID childId){
        List<ChildVaccineSchedule> list = childVaccineRepository.findByChildIdOrderByDueDateAsc(childId);
        LocalDate today = LocalDate.now();

        // Evaluasi apakah ada jadwal yang terlewat
        for (ChildVaccineSchedule item : list) {
            item.evaluatedOverdue(today);
        }

        return list.stream().map(ChildVaccineResponse::fromDomain).toList();
    }
}
