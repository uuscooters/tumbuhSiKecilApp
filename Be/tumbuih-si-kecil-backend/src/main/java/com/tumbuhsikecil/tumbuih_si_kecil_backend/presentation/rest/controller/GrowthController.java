package com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.controller;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.GrowthRecordResponse;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.RecordGrowthCommand;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase.GetChildGrowthHistoryUseCase;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase.RecordGrowthUseCase;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.request.RecordGrowthRequest;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.response.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/growth")
public class GrowthController {

    private final RecordGrowthUseCase recordGrowthUseCase;
    private final GetChildGrowthHistoryUseCase getChildGrowthHistoryUseCase;

    public GrowthController(
            RecordGrowthUseCase recordGrowthUseCase,
            GetChildGrowthHistoryUseCase getChildGrowthHistoryUseCase) {
        this.recordGrowthUseCase = recordGrowthUseCase;
        this.getChildGrowthHistoryUseCase = getChildGrowthHistoryUseCase;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<GrowthRecordResponse>> recordGrowth(
            @Valid @RequestBody RecordGrowthRequest request,
            Authentication authentication
    ){
        UUID loggedUserId = (UUID) authentication.getPrincipal();

        RecordGrowthCommand command = new RecordGrowthCommand(
                loggedUserId,
                request.childId(),
                request.measurementDate(),
                request.weightKg(),
                request.heightCm(),
                request.headCircumferenceCm(),
                request.notes()
        );

        GrowthRecordResponse response = recordGrowthUseCase.execute(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Data pertumbuhan berhasil dievaluasi sesuai standar WHO", response));
    }

    @GetMapping("/child/{childId}")
    public ResponseEntity<ApiResponse<List<GrowthRecordResponse>>> getChildGrowthHistory(
            @PathVariable UUID childId,
            Authentication authentication
    ){
        UUID loggedUserId = (UUID) authentication.getPrincipal();

        List<GrowthRecordResponse> history = getChildGrowthHistoryUseCase.execute(loggedUserId, childId);
        return ResponseEntity.ok(ApiResponse.ok( "Riwayat pertumbuhan berhasi diambil", history));
    }

}
