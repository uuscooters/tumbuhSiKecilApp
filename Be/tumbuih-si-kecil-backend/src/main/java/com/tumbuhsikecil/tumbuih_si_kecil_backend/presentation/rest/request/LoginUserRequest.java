package com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginUserRequest(
        @NotBlank(message = "Email is Required")
        @Email(message = "Format email is not valid")
        String email,

        @NotBlank(message = "Password is Required")
        String password
) { }
