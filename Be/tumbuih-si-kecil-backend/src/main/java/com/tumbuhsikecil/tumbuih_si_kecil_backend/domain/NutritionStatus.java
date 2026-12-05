package com.tumbuhsikecil.tumbuih_si_kecil_backend.domain;

public enum NutritionStatus {
    // kategori berat badan menurut umur (weight for age)
    SEVERELY_WASTED("Gizi Buruk"),
    WASTED("Gizi Kurang"),
    NORMAL("Gizi Baik / Normal"),
    RISK_OF_OVERWEIGHT("Berisiko Gizi Lebih"),
    OVERWEIGHT("Gizi Lebih"),
    OBESE("Obesitas"),

    // kategori tinggi badan menurut umur / stunting (Height for age)
    SEVERELY_STUNTED("Sangat Pendek (Severely Stunted"),
    STUNTED("Pendek (Stunted)"),
    NORMAL_HEIGHT("Normal"),
    TALL("Tinggi");

    private final String description;

    NutritionStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
