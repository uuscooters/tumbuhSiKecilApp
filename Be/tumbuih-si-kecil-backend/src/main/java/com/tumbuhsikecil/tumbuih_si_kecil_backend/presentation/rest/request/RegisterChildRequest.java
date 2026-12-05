package com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.request;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;
import java.util.UUID;

public record RegisterChildRequest(

        @NotBlank(message = "Name child is required")
        String name,

        @NotNull(message = "Gender is required (BOY or GIRL) ")
        Gender gender,

        @NotNull(message = "Date of Birth is Required")
        @PastOrPresent(message = "Date of Birth cannot be in the future")
        LocalDate dateOfBirth,

        String photoUrl
) {
}
