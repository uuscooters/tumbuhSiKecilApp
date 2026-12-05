package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.Gender;

import java.time.LocalDate;
import java.util.UUID;

public record RegisterChildCommand(
        UUID userId,
        String name,
        Gender gender,
        LocalDate dateOfBirth,
        String photoUrl
) {}
