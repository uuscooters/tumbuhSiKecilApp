package com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.controller;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.ChildVaccineResponse;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.CompleteVaccineCommand;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase.CompleteVaccineUseCase;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase.GetChildVaccinesUseCase;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.ChildVaccineSchedule;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.request.CompleteVaccineRequest;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.response.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api/v1/immunizations")
public class ImmunizationController {

    private final GetChildVaccinesUseCase getChildVaccinesUseCase;
    private final CompleteVaccineUseCase completeVaccineUseCase;

    public ImmunizationController(
            GetChildVaccinesUseCase getChildVaccinesUseCase,
            CompleteVaccineUseCase completeVaccineUseCase) {
        this.getChildVaccinesUseCase = getChildVaccinesUseCase;
        this.completeVaccineUseCase = completeVaccineUseCase;
    }

    @GetMapping("/child/{childId}")
    public ResponseEntity<ApiResponse<List<ChildVaccineResponse>>> getChildVaccines(
            @PathVariable UUID childId,
            Authentication authentication
    ){
        UUID loggedInUSerId = (UUID) authentication.getPrincipal();

        List<ChildVaccineResponse> schedules = getChildVaccinesUseCase.execute(loggedInUSerId, childId);
        return ResponseEntity.ok(ApiResponse.ok("Daftar jadwal vaksin anak berhasil diambil", schedules));
    }

    @PatchMapping("/{scheduledId}/complete")
    public ResponseEntity<ApiResponse<ChildVaccineResponse>> completeVaccine(
            @PathVariable UUID scheduledId,
            @Valid @RequestBody CompleteVaccineRequest request,
            Authentication authentication
    ){
        UUID loggedInUSerId = (UUID) authentication.getPrincipal();

        CompleteVaccineCommand command = new CompleteVaccineCommand(
                loggedInUSerId,
                scheduledId,
                request.administeredDate(),
                request.clinicName(),
                request.batchNumber(),
                request.notes()
        );

        ChildVaccineResponse response = completeVaccineUseCase.execute(command);
        return ResponseEntity.ok(ApiResponse.ok("Vaksin berhasil ditandai selesai!", response));
    }
}
