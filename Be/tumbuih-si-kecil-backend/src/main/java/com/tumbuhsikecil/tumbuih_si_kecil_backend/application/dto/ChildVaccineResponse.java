package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.ChildVaccineSchedule;

import java.time.LocalDate;
import java.util.UUID;

public record ChildVaccineResponse(
        UUID id,
        UUID childId,
        String vaccineName,
        int recommendedAgeInMonth,
        LocalDate dueDate,
        LocalDate administeredDate,
        String status,
        String clinicName,
        String batchNumber,
        String notes
) {
    public static ChildVaccineResponse fromDomain(ChildVaccineSchedule schedule) {
        return new ChildVaccineResponse(
                schedule.getId(),
                schedule.getChildId(),
                schedule.getVaccineName(),
                schedule.getRecommendedAgeInMonths(),
                schedule.getDueDate(),
                schedule.getAdministeredDate(),
                schedule.getStatus().name(),
                schedule.getClinicName(),
                schedule.getBatchNumber(),
                schedule.getNotes()
        );
    }
}
