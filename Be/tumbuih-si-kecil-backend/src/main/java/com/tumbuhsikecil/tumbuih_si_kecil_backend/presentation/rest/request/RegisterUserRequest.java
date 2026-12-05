package com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterUserRequest(
       @NotBlank(message = "Email is Required")
       @Email(message = "Format email is not valid")
       String email,

       @NotBlank
       @Size(min = 6, message = "Password minimum 6 character")
       String password,

       @NotBlank(message = "Full name is Required")
       String fullName
) {
}
