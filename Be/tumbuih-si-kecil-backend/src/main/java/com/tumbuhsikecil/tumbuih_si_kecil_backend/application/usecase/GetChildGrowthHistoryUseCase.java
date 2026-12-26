package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.GrowthRecordResponse;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.exception.ResourceNotFoundException;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.ChildRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.GrowthRecordRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public class GetChildGrowthHistoryUseCase {

    private final ChildRepository childRepository;
    private final GrowthRecordRepository growthRecordRepository;

    public GetChildGrowthHistoryUseCase(GrowthRecordRepository growthRecordRepository,  ChildRepository childRepository) {
        this.growthRecordRepository = growthRecordRepository;
        this.childRepository = childRepository;
    }

    @Transactional(readOnly = true)
    public List<GrowthRecordResponse> execute(UUID userId,UUID childId) {
        childRepository.findByIdAndUserId(childId, userId).orElseThrow(
                () -> new ResourceNotFoundException("Data anak tidak ditemukan")
        );
        return  growthRecordRepository.findByChildIdOrderByMeasurementDateAsc(childId).stream()
                .map(GrowthRecordResponse::fromDomain)
                .toList();
    }
}
