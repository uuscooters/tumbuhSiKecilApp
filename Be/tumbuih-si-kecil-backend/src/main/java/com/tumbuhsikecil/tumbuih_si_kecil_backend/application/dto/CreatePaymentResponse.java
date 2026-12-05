package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto;

public record CreatePaymentResponse(
        String orderId,
        Long grossAmount,
        String snapToken,
        String redirectUrl
) {
}
