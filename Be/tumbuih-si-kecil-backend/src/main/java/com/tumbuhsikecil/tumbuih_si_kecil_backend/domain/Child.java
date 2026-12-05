package com.tumbuhsikecil.tumbuih_si_kecil_backend.domain;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.Period;
import java.util.UUID;

@Data
public class Child {
    private UUID id;
    private UUID userId;
    private String name;
    private Gender gender;
    private LocalDate dateOfBirth;
    private String photoUrl;


    public Child() {}

    public Child(UUID id, UUID userId, String name, Gender gender, LocalDate dateOfBirth, String photoUrl) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
        this.photoUrl = photoUrl;
    }

    public static Child create(UUID userId, String name, Gender gender, LocalDate dateOfBirth, String photoUrl) {
        return new Child(UUID.randomUUID(), userId, name, gender, dateOfBirth, photoUrl);
    }

    public int getAgeInMonthsAt(LocalDate date) {
        if(dateOfBirth == null || date == null) return 0;
        Period period = Period.between(dateOfBirth, date);
        return (period.getYears() * 12) + period.getMonths();
    }

    public int getAgeInMonthsNow() {
        return getAgeInMonthsAt(LocalDate.now());
    }


}
