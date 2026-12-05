package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.GrowthRecordResponse;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.GrowthRecordRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class GetChildGrowthHistoryUseCase {

    private final GrowthRecordRepository growthRecordRepository;

    public GetChildGrowthHistoryUseCase(GrowthRecordRepository repository) {
        this.growthRecordRepository = repository;
    }

    public List<GrowthRecordResponse> execute(UUID childId) {
        return growthRecordRepository.findByChildIdOrderByMeasurementDateAsc(childId).stream()
                .map(GrowthRecordResponse::fromDomain)
                .toList();
    }
}
