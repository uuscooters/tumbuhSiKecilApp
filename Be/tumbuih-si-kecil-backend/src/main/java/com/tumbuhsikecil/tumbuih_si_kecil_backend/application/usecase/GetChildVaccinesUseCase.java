package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.ChildVaccineResponse;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.exception.ResourceNotFoundException;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.ChildVaccineSchedule;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.ChildRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.ChildVaccineRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class GetChildVaccinesUseCase {
    private final ChildRepository childRepository;
    private final ChildVaccineRepository childVaccineRepository;

    public GetChildVaccinesUseCase(
            ChildRepository childRepository,
            ChildVaccineRepository childVaccineRepository
    ){
        this.childRepository = childRepository;
        this.childVaccineRepository = childVaccineRepository;
    }

    @Transactional(readOnly = true)
    public List<ChildVaccineResponse> execute(UUID userId, UUID childId){
        childRepository.findByIdAndUserId(childId,userId).orElseThrow(
                ()->new ResourceNotFoundException("Data anak tidak ditemukan"));

        List<ChildVaccineSchedule> list = childVaccineRepository.findByChildIdOrderByDueDateAsc(childId);
        LocalDate today = LocalDate.now();

        // Evaluasi apakah ada jadwal yang terlewat
        for (ChildVaccineSchedule item : list) {
            item.evaluatedOverdue(today);
        }

        return list.stream().map(ChildVaccineResponse::fromDomain).toList();
    }
}
