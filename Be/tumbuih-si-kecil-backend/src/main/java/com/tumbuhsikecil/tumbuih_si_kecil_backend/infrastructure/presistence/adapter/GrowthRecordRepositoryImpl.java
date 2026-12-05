package com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.adapter;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.GrowthRecord;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.GrowthRecordRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.entity.GrowthRecordEntity;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.repository.GrowthRecordDataRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class GrowthRecordRepositoryImpl implements GrowthRecordRepository {

    private final GrowthRecordDataRepository growthRecordDataRepository;

    public GrowthRecordRepositoryImpl(GrowthRecordDataRepository growthRecordDataRepository) {
        this.growthRecordDataRepository = growthRecordDataRepository;
    }

    @Override
    public GrowthRecord save(GrowthRecord record) {
        GrowthRecordEntity entity = toEntity(record);
        GrowthRecordEntity saved = growthRecordDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<GrowthRecord> findById(UUID id) {
        return growthRecordDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<GrowthRecord> findByChildIdOrderByMeasurementDateAsc(UUID childId) {
        return growthRecordDataRepository.findByChildIdOrderByMeasurementDateAsc(childId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        growthRecordDataRepository.deleteById(id);
    }

    private GrowthRecordEntity toEntity(GrowthRecord growthRecord) {
        return new GrowthRecordEntity(
                growthRecord.getId(),
                growthRecord.getChildId(),
                growthRecord.getMeasurementDate(),
                growthRecord.getAgeInMonths(),
                growthRecord.getWeightKg(),
                growthRecord.getHeightCm(),
                growthRecord.getHeadCircumferenceCm(),
                growthRecord.getWeightForAgeZScore(),
                growthRecord.getWeightForAgeStatus(),
                growthRecord.getHeightForAgeZScore(),
                growthRecord.getHeightForAgeStatus(),
                growthRecord.getNotes()
        );
    }

    private GrowthRecord toDomain(GrowthRecordEntity entity) {
        return new GrowthRecord(
                entity.getId(),
                entity.getChildId(),
                entity.getMeasurementDate(),
                entity.getAgeInMonths(),
                entity.getWeightKg(),
                entity.getHeightCm(),
                entity.getHeadCircumferenceCm(),
                entity.getWeightForAgeZScore(),
                entity.getWeightForAgeStatus(),
                entity.getHeightForAgeZScore(),
                entity.getHeightForAgeStatus(),
                entity.getNotes()
        );
    }
}
