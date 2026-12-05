package com.tumbuhsikecil.tumbuih_si_kecil_backend.domain;

import lombok.Getter;

@Getter
public enum VaccineStatus {
    UPCOMING("Akan Datang"),
    OVERDUE("Terlewat"),
    COMPLETED("Selesai");

    private final String description;

    VaccineStatus(String description) {
    this.description = description;
    }

}


