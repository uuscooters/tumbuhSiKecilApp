package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.service;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.CreatePaymentResponse;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.exception.ResourceNotFoundException;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.User;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.UserRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.entity.SubscriptionOrderEntity;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.repository.SubscriptionOrderDataRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class MidtransPaymentService {

    private final String serverKey;
    private final String snapUrl;

    private final SubscriptionOrderDataRepository orderRepository;
    private final UserRepository userRepository;
    private final RestClient restClient;

    @Autowired
    public MidtransPaymentService(
            SubscriptionOrderDataRepository orderRepository,
            UserRepository userRepository,
            RestClient.Builder restClientBuilder,
            @Value("${midtrans.server-key}") String serverKey,
            @Value("${midtrans.snap-url}") String snapUrl
    ) {
        if (serverKey == null || serverKey.isBlank()) {
            throw new IllegalStateException("MIDTRANS_SERVER_KEY wajib di set. Aplikasi tidak boleh start tanpa server key.");
        }
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.restClient = restClientBuilder.clone().build();
        this.serverKey = serverKey;
        this.snapUrl = snapUrl;
    }

    public MidtransPaymentService(
            SubscriptionOrderDataRepository orderRepository,
            UserRepository userRepository,
            String serverKey,
            String snapUrl
    ) {
        this(orderRepository, userRepository, RestClient.builder(), serverKey, snapUrl);
    }

    public CreatePaymentResponse createTransaction(UUID userId) {
        User user = userRepository.findById(userId).orElseThrow(
                () -> new ResourceNotFoundException("Pengguna tidak ditemukan")
        );

        String orderId = "VIP-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8);
        long amount = 99000L;

        Map<String, Object> requestBody = getRequestBody(orderId, amount, user);

        String authHeader = "Basic " +
                Base64.getEncoder().encodeToString((serverKey + ":").getBytes(StandardCharsets.UTF_8));

        Map<?, ?> response = restClient.post()
                .uri(snapUrl)
                .header("Authorization", authHeader)
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(Map.class);

        if (response == null) {
            throw new IllegalStateException("Respons Midtrans Snap kosong");
        }

        String snapToken = extractNonBlankString(response.get("token"));
        if (snapToken == null) {
            snapToken = extractNonBlankString(response.get("snap_token"));
        }
        String redirectUrl = extractNonBlankString(response.get("redirect_url"));

        if (snapToken == null || redirectUrl == null) {
            throw new IllegalStateException("Respons Midtrans Snap tidak menyertakan token atau redirect_url");
        }

        SubscriptionOrderEntity order = new SubscriptionOrderEntity(
                UUID.randomUUID(),
                userId,
                orderId,
                amount,
                "PENDING",
                snapToken,
                redirectUrl
        );

        orderRepository.save(order);

        return new CreatePaymentResponse(orderId, amount, snapToken, redirectUrl);
    }

    @Transactional
    public void handleMidtransNotification(Map<String, Object> payload) {
        if (payload == null) {
            throw new IllegalArgumentException("Payload notifikasi Midtrans tidak boleh kosong");
        }

        String orderId = requireNonBlankString(payload, "order_id");
        String statusCode = requireNonBlankString(payload, "status_code");
        String grossAmount = requireNonBlankString(payload, "gross_amount");
        String signatureKey = requireNonBlankString(payload, "signature_key");
        String transactionStatus = requireNonBlankString(payload, "transaction_status");
        String paymentType = optionalString(payload, "payment_type");
        String fraudStatus = optionalString(payload, "fraud_status");

        String expectedSignature = hashSha512(orderId + statusCode + grossAmount + serverKey);
        byte[] expectedBytes = expectedSignature.getBytes(StandardCharsets.UTF_8);
        byte[] providedBytes = signatureKey.trim().toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(expectedBytes, providedBytes)) {
            throw new SecurityException("Invalid Signature Key from Midtrans Webhook");
        }

        SubscriptionOrderEntity order = orderRepository.findByOrderId(orderId).orElseThrow(
                () -> new ResourceNotFoundException("Pesanan tidak ditemukan")
        );

        verifyGrossAmount(grossAmount, order.getGrossAmount());

        if ("SETTLEMENT".equalsIgnoreCase(order.getStatus())) {
            return;
        }

        order.setPaymentType(paymentType);

        boolean isValidSettlement = "settlement".equalsIgnoreCase(transactionStatus)
                || ("capture".equalsIgnoreCase(transactionStatus) && "accept".equalsIgnoreCase(fraudStatus));

        if (isValidSettlement) {
            order.setStatus("SETTLEMENT");
            order.setPaidAt(LocalDateTime.now());
            orderRepository.save(order);

            User user = userRepository.findById(order.getUserId()).orElseThrow(
                    () -> new ResourceNotFoundException("Pengguna pesanan tidak ditemukan")
            );
            user.setPremium(true);
            userRepository.save(user);
        } else if ("capture".equalsIgnoreCase(transactionStatus)) {
            order.setStatus("deny".equalsIgnoreCase(fraudStatus) ? "DENIED" : "CHALLENGE");
            orderRepository.save(order);
        } else if ("deny".equalsIgnoreCase(transactionStatus)) {
            order.setStatus("DENIED");
            orderRepository.save(order);
        } else if ("expire".equalsIgnoreCase(transactionStatus)) {
            order.setStatus("EXPIRED");
            orderRepository.save(order);
        } else if ("cancel".equalsIgnoreCase(transactionStatus)) {
            order.setStatus("CANCELLED");
            orderRepository.save(order);
        } else if ("pending".equalsIgnoreCase(transactionStatus)) {
            order.setStatus("PENDING");
            orderRepository.save(order);
        }
    }

    private static void verifyGrossAmount(String rawGrossAmount, Long expectedOrderAmount) {
        BigDecimal notifiedAmount;
        try {
            notifiedAmount = new BigDecimal(rawGrossAmount.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Format gross_amount tidak valid");
        }
        if (expectedOrderAmount == null || notifiedAmount.compareTo(BigDecimal.valueOf(expectedOrderAmount)) != 0) {
            throw new IllegalArgumentException("Nominal gross_amount tidak sesuai dengan pesanan");
        }
    }

    private static String requireNonBlankString(Map<String, Object> payload, String fieldName) {
        Object raw = payload.get(fieldName);
        if (!(raw instanceof String str) || str.isBlank()) {
            throw new IllegalArgumentException("Field wajib tidak valid atau kosong: " + fieldName);
        }
        return str;
    }

    private static String optionalString(Map<String, Object> payload, String fieldName) {
        Object raw = payload.get(fieldName);
        if (raw == null) {
            return null;
        }
        if (!(raw instanceof String str)) {
            throw new IllegalArgumentException("Format field tidak valid: " + fieldName);
        }
        return str;
    }

    private String hashSha512(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Gagal menghitung SHA-512", e);
        }
    }

    private static String extractNonBlankString(Object raw) {
        if (raw instanceof String str && !str.isBlank()) {
            return str;
        }
        return null;
    }

    private static @NonNull Map<String, Object> getRequestBody(String orderId, long amount, User user) {
        Map<String, Object> transactionDetails = Map.of(
                "order_id", orderId,
                "gross_amount", amount
        );

        Map<String, Object> customerDetails = Map.of(
                "first_name", user.getFullName(),
                "email", user.getEmail()
        );

        List<Map<String, Object>> itemDetails = List.of(Map.of(
                "id", "VIP_YEARLY",
                "price", amount,
                "quantity", 1,
                "name", "Langganan Tumbuh si Kecil VIP 1 Tahun"
        ));

        return Map.of(
                "transaction_details", transactionDetails,
                "customer_details", customerDetails,
                "item_details", itemDetails
        );
    }
}
