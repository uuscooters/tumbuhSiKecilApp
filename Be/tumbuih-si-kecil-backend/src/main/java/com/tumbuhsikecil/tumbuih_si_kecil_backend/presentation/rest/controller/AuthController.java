package com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.controller;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.AuthTokenResponse;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.RegisterUserCommand;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase.LoginUserUseCase;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase.RegisterUserUseCase;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.request.LoginUserRequest;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.request.RegisterUserRequest;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.response.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUserUseCase loginUserUseCase;

    public AuthController(RegisterUserUseCase registerUserUseCase, LoginUserUseCase loginUserUseCase) {
        this.registerUserUseCase = registerUserUseCase;
        this.loginUserUseCase = loginUserUseCase;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthTokenResponse>> register(
            @Valid @RequestBody RegisterUserRequest request
            ){
        RegisterUserCommand command = new RegisterUserCommand(request.email(), request.password(), request.fullName());
        AuthTokenResponse response = registerUserUseCase.execute(command);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Register Success", response));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthTokenResponse>> login(
            @Valid @RequestBody LoginUserRequest request
    ) {
        AuthTokenResponse response = loginUserUseCase.execute(request.email(), request.password());
        return ResponseEntity.ok(ApiResponse.ok("Login Success", response));
    }

}
