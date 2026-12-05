package com.tumbuhsikecil.tumbuih_si_kecil_backend.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class GrowthRecord {
    private UUID id;
    private UUID childId;
    private LocalDate measurementDate;
    private int ageInMonths;
    private BigDecimal weightKg;
    private BigDecimal heightCm;
    private BigDecimal headCircumferenceCm;
    private BigDecimal weightForAgeZScore;
    private NutritionStatus weightForAgeStatus;
    private BigDecimal heightForAgeZScore;
    private NutritionStatus heightForAgeStatus;
    private String notes;

    public GrowthRecord(){}

    public GrowthRecord(
            UUID id,
            UUID childId,
            LocalDate measurementDate,
            int ageInMonths,
            BigDecimal weightKg,
            BigDecimal heightCm,
            BigDecimal headCircumferenceCm,
            BigDecimal weightForAgeZScore,
            NutritionStatus weightForAgeStatus,
            BigDecimal heightForAgeZScore,
            NutritionStatus heightForAgeStatus,
            String notes
    ){
        this.id = id;
        this.childId = childId;
        this.measurementDate = measurementDate;
        this.ageInMonths = ageInMonths;
        this.weightKg = weightKg;
        this.heightCm = heightCm;
        this.headCircumferenceCm = headCircumferenceCm;
        this.weightForAgeZScore = weightForAgeZScore;
        this.weightForAgeStatus = weightForAgeStatus;
        this.heightForAgeZScore = heightForAgeZScore;
        this.heightForAgeStatus = heightForAgeStatus;
        this.notes = notes;
    }
}
