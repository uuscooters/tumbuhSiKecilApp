package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto;

public record RegisterUserCommand(
        String email,
        String password,
        String fullName
) {}
