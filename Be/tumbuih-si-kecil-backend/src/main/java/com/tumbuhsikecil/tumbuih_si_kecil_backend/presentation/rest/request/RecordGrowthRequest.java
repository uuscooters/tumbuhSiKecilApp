package com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record RecordGrowthRequest(
        @NotNull(message = "Child Id wajib diisi")
        UUID childId,

        @NotNull(message = "Tanggal pengukuran wajib diisi")
        @PastOrPresent(message = "Tanggal pengukuran tidak boleh di masa depan")
        LocalDate measurementDate,

        @NotNull(message = "Berat badan wajib diisi")
        @DecimalMin(value = "0.5", message = "Berat badan minimal 0.5 kg")
        BigDecimal weightKg,

        @NotNull(message = "Tinggi/panjang badan wajib diisi")
        @DecimalMin(value = "20.0", message = " Tinggi badan minimal 20 cm")
        BigDecimal heightCm,

        BigDecimal headCircumferenceCm,

        String notes
) {
}
