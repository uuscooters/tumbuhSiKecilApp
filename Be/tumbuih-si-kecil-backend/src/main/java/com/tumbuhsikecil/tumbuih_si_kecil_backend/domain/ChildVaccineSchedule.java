package com.tumbuhsikecil.tumbuih_si_kecil_backend.domain;

import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class ChildVaccineSchedule {
    private UUID id;
    private UUID childId;
    private String vaccineName;
    private int recommendedAgeInMonths;
    private LocalDate dueDate;
    private LocalDate administeredDate;
    private VaccineStatus status;
    private String clinicName;
    private String batchNumber;
    private String notes;

    public ChildVaccineSchedule() {}

    public ChildVaccineSchedule(
      UUID id,
      UUID childId,
      String vaccineName,
      int recommendedAgeInMonths,
      LocalDate dueDate,
      LocalDate administeredDate,
      VaccineStatus status,
      String clinicName,
      String batchNumber,
      String notes
    ){
        this.id = id;
        this.childId = childId;
        this.vaccineName = vaccineName;
        this.recommendedAgeInMonths = recommendedAgeInMonths;
        this.dueDate = dueDate;
        this.administeredDate = administeredDate;
        this.status = status;
        this.clinicName = clinicName;
        this.batchNumber = batchNumber;
        this.notes = notes;
    }

    public static ChildVaccineSchedule create(
            UUID childId,
            String vaccineName,
            int ageInMonths,
            LocalDate dueDate
    ) {
        return new ChildVaccineSchedule(
                UUID.randomUUID(),
                childId,
                vaccineName,
                ageInMonths,
                dueDate,
                null,
                VaccineStatus.UPCOMING,
                null,
                null,
                null
        );
    }

    public void markAsCompleted(
            LocalDate administeredDate,
            String clinicName,
            String batchNumber,
            String notes
    ){
        if(administeredDate == null){
            throw  new IllegalArgumentException("Tanggal suntik vaksin wajib diisi");
        }
        this.administeredDate = administeredDate;
        this.clinicName = clinicName;
        this.batchNumber = batchNumber;
        this.notes = notes;
        this.status = VaccineStatus.COMPLETED;
    }

    public void evaluatedOverdue(LocalDate today){
        if(this.status == VaccineStatus.UPCOMING && today.isAfter(this.dueDate) ){
            this.status = VaccineStatus.OVERDUE;
        }
    }

}
