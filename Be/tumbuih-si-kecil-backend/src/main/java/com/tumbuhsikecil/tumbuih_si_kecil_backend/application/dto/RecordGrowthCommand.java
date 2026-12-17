package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record RecordGrowthCommand(
        UUID userId,
        UUID childId,
        LocalDate measurementDate,
        BigDecimal weightKg,
        BigDecimal heightCm,
        BigDecimal headCircumferenceCm,
        String notes
) {
}
