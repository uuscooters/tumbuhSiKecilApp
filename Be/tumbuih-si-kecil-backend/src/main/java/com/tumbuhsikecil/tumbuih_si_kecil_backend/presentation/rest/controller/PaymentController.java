package com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.controller;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.CreatePaymentResponse;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.service.MidtransPaymentService;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final MidtransPaymentService paymentService;

    public PaymentController(MidtransPaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/create-transaction")
    public ResponseEntity<ApiResponse<CreatePaymentResponse>> createTransaction(
            Authentication authentication
    ) {
        UUID userId = (UUID) authentication.getPrincipal();
        CreatePaymentResponse response = paymentService.createTransaction(userId);
        return ResponseEntity.ok(ApiResponse.ok("Transaksi pembayaran berhasil dibuat", response));
    }

    @PostMapping("/midtrans-callback")
    public ResponseEntity<ApiResponse<String>> midtransCallback(
            @RequestBody Map<String, Object> payload
    ) {
        paymentService.handleMidtransNotification(payload);
        return ResponseEntity.ok(ApiResponse.ok("Notifikasi pembayaran berhasil diproses", "OK"));
    }
}
