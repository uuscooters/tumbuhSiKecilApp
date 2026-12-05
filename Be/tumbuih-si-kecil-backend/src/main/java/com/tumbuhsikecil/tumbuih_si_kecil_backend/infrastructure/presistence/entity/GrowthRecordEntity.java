package com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.entity;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.NutritionStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "growth_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GrowthRecordEntity {

    @Id
    private UUID id;

    @Column(name = "child_id", nullable = false)
    private UUID childId;

    @Column(name = "measurement_date", nullable = false)
    private LocalDate measurementDate;

    @Column(name = "age_in_months", nullable = false)
    private int ageInMonths;

    @Column(name = "weight_kg", nullable = false, precision = 5, scale = 2)
    private BigDecimal weightKg;

    @Column(name = "height_cm", nullable = false, precision = 5, scale = 2)
    private BigDecimal heightCm;

    @Column(name = "head_circumference_cm", precision = 5, scale = 2)
    private BigDecimal headCircumferenceCm;

    @Column(name = "weight_for_age_z_score", precision = 5, scale = 2)
    private BigDecimal weightForAgeZScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "weight_for_age_status")
    private NutritionStatus weightForAgeStatus;

    @Column(name = "height_for_age_z_score", precision = 5, scale = 2)
    private BigDecimal heightForAgeZScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "height_for_age_status")
    private NutritionStatus heightForAgeStatus;

    @Column(name = "notes")
    private String notes;

}


