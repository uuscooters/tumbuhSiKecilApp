package com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.controller;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.ChildResponse;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.RegisterChildCommand;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase.GetChildrenByUseCase;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase.RegisterChildUseCase;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.request.RegisterChildRequest;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.response.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/children")
public class ChildController {

    private final RegisterChildUseCase registerChildUseCase;
    private final GetChildrenByUseCase getChildrenByUseCase;

    public ChildController(RegisterChildUseCase registerChildUseCase, GetChildrenByUseCase getChildrenByUseCase) {
        this.registerChildUseCase = registerChildUseCase;
        this.getChildrenByUseCase = getChildrenByUseCase;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ChildResponse>> registerChild(
            @Valid @RequestBody RegisterChildRequest request,
            Authentication authentication
            ) {

        UUID loggedInUserId = (UUID) authentication.getPrincipal();

        RegisterChildCommand command = new RegisterChildCommand(
                loggedInUserId,
                request.name(),
                request.gender(),
                request.dateOfBirth(),
                request.photoUrl()
        );

        ChildResponse response = registerChildUseCase.execute(command);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Profile child created", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ChildResponse>>> getMyChildren(Authentication authentication) {
        UUID loggedInUserId = (UUID) authentication.getPrincipal();
        List<ChildResponse> response = getChildrenByUseCase.execute(loggedInUserId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.ok("Profile children", response));
    }
}
