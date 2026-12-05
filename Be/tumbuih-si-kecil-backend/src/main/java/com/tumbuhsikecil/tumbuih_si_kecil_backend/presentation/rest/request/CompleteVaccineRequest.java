package com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

public record CompleteVaccineRequest(
        @NotNull(message = "Tanggal suntik wajib diisi")
        @PastOrPresent(message = "Tanggal suntik tidak boleh dimasa depan" )
        LocalDate administeredDate,

        @NotBlank(message = "Nama klinik atau puskesmas wajib diisi")
        String clinicName,

        String batchNumber,

        String notes
) { }
