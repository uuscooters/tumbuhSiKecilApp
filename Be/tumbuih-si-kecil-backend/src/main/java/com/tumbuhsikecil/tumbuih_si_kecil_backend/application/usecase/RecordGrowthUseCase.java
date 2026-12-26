package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.GrowthRecordResponse;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.RecordGrowthCommand;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.exception.ResourceNotFoundException;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.Child;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.GrowthRecord;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.ZScoreResult;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.ChildRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.GrowthRecordRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.service.WhoGrowthCalculator;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class RecordGrowthUseCase {

    private final ChildRepository childRepository;
    private final GrowthRecordRepository growthRecordRepository;
    private final WhoGrowthCalculator  whoGrowthCalculator;

    public RecordGrowthUseCase(
            ChildRepository childRepository,
            GrowthRecordRepository growthRecordRepository,
            WhoGrowthCalculator whoGrowthCalculator
    ) {
        this.childRepository = childRepository;
        this.growthRecordRepository = growthRecordRepository;
        this.whoGrowthCalculator = whoGrowthCalculator;
    }

    @Transactional
    public GrowthRecordResponse execute(RecordGrowthCommand command) {
        Child child = childRepository.findByIdAndUserId(command.childId(), command.userId())
                .orElseThrow(() -> new ResourceNotFoundException("Data anak tidak ditemukan"));

        int ageInMonths = child.getAgeInMonthsAt(command.measurementDate());

        ZScoreResult zSore = whoGrowthCalculator.calculate(
                child.getGender(),
                ageInMonths,
                command.weightKg().doubleValue(),
                command.heightCm().doubleValue()
        );

        GrowthRecord record = new GrowthRecord(
                UUID.randomUUID(),
                child.getId(),
                command.measurementDate(),
                ageInMonths,
                command.weightKg(),
                command.heightCm(),
                command.headCircumferenceCm(),
                zSore.weightForAgeZScore(),
                zSore.weightForAgeStatus(),
                zSore.heightForAgeZScore(),
                zSore.heightForAgeStatus(),
                command.notes()
        );

        GrowthRecord saved = growthRecordRepository.save(record);
        return GrowthRecordResponse.fromDomain(saved);
    }
}
