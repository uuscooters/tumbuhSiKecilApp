package com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.controller;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.AuthTokenResponse;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.RegisterUserCommand;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase.LoginUserUseCase;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase.LogoutUserUseCase;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase.RefreshAccessTokenUseCase;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase.RegisterUserUseCase;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.request.LoginUserRequest;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.request.RefreshTokenRequest;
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
    private final RefreshAccessTokenUseCase refreshAccessTokenUseCase;
    private final LogoutUserUseCase logoutUserUseCase;

    public AuthController(
            RegisterUserUseCase registerUserUseCase,
            LoginUserUseCase loginUserUseCase,
            RefreshAccessTokenUseCase refreshAccessTokenUseCase,
            LogoutUserUseCase logoutUserUseCase
    ) {
        this.registerUserUseCase = registerUserUseCase;
        this.loginUserUseCase = loginUserUseCase;
        this.refreshAccessTokenUseCase = refreshAccessTokenUseCase;
        this.logoutUserUseCase = logoutUserUseCase;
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

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthTokenResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request
    ) {
        AuthTokenResponse response = refreshAccessTokenUseCase.execute(request.refreshToken());
        return ResponseEntity.ok(ApiResponse.ok("Token Refresh Success", response));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @Valid @RequestBody RefreshTokenRequest request
    ) {
        logoutUserUseCase.execute(request.refreshToken());
        return ResponseEntity.ok(ApiResponse.ok("Logout Success", null));
    }

}
