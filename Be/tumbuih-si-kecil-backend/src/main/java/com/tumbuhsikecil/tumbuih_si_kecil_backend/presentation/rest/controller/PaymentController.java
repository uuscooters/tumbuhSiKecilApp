package com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.controller;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.CreatePaymentResponse;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.service.MidtransPaymentService;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.presentation.rest.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("api/v1/payments")
public class PaymentController {

    private final MidtransPaymentService paymentService;

    public PaymentController(MidtransPaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/create-transaction")
    public ResponseEntity<ApiResponse<CreatePaymentResponse>> crateTransaction(
            @AuthenticationPrincipal String userIdString
    ) {
        UUID userId = UUID.fromString(userIdString);
        CreatePaymentResponse response = paymentService.createTransaction(userId);
        return ResponseEntity.ok(ApiResponse.ok("Transaksi pembayaran berhasil dibuat", response));
    }

    public ResponseEntity<String> midtransCallback(
            @RequestBody Map<String, Object> payload
            ){
        paymentService.handleMidtransNotification(payload);
        return ResponseEntity.ok("OK");
    }
}
