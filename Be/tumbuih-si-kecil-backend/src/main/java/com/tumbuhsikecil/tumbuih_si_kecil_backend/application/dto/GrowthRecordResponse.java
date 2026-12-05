package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.GrowthRecord;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record GrowthRecordResponse(
        UUID id,
        UUID childId,
        LocalDate measurementDate,
        int ageInMonths,
        BigDecimal weightKg,
        BigDecimal heightCm,
        BigDecimal headCircumferenceCm,
        BigDecimal weightForAgeZScore,
        String weightForAgeStatus,
        BigDecimal heightForAgeZScore,
        String heightForAgeStatus,
        String notes
) {
    public static GrowthRecordResponse fromDomain(GrowthRecord g) {
        return new GrowthRecordResponse(
                g.getId(),
                g.getChildId(),
                g.getMeasurementDate(),
                g.getAgeInMonths(),
                g.getWeightKg(),
                g.getHeightCm(),
                g.getHeadCircumferenceCm(),
                g.getWeightForAgeZScore(),
                g.getWeightForAgeStatus() != null ? g.getWeightForAgeStatus().getDescription() : null,
                g.getHeightForAgeZScore(),
                g.getHeightForAgeStatus() != null ? g.getHeightForAgeStatus().getDescription() : null,
                g.getNotes()

        );
    }
}
