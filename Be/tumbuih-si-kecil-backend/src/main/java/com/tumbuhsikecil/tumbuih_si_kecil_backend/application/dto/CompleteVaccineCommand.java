package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto;

import java.time.LocalDate;
import java.util.UUID;

public record CompleteVaccineCommand(
        UUID userId,
        UUID scheduleId,
        LocalDate administeredDate,
        String clinicName,
        String batchNumber,
        String notes
) {}
