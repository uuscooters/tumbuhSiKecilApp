package com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.entity;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.VaccineStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "child_vaccine_schedules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChildVaccineScheduleEntity {

    @Id
    private UUID id;

    @Column(name = "child_id", nullable = false)
    private UUID childId;

    @Column(name = "vaccine_name", nullable = false)
    private String vaccineName;

    @Column(name = "recommende_age_in_months", nullable = false)
    private int recommendedAgeInMonths;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "administered_date")
    private LocalDate administeredDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private VaccineStatus status;

    @Column(name = "clinic_name")
    private String clinicName;

    @Column(name = "batch_number")
    private String batchNumber;

    @Column(name = "notes")
    private String notes;
}
