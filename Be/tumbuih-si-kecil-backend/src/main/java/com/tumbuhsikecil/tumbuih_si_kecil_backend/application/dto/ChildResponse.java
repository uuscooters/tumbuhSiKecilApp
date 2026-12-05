package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.Child;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.Gender;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ChildResponse(
        UUID id,
        UUID userId,
        String name,
        Gender gender,
        LocalDate dateOfBirth,
        int ageInMonths,
        String photoUrl
) {
   public static ChildResponse fromDomain(Child child) {
       return new ChildResponse(
               child.getId(),
               child.getUserId(),
               child.getName(),
               child.getGender(),
               child.getDateOfBirth(),
               child.getAgeInMonthsNow(),
               child.getPhotoUrl()
       );
   }
}

