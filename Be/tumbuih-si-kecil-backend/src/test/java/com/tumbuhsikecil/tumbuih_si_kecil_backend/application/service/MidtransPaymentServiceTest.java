package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.service;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.User;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.UserRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.entity.SubscriptionOrderEntity;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.entity.UserEntity;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.repository.SubscriptionOrderDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MidtransPaymentServiceTest {

    @Mock
    private SubscriptionOrderDataRepository orderDataRepository;

    @Mock
    private UserRepository userRepository;

    private MidtransPaymentService paymentService;
    private final String dummyServerKey = "SB-Mid-server-TESTKEY123";

    @BeforeEach
    void setUp() {
        paymentService = new MidtransPaymentService(orderDataRepository, userRepository, dummyServerKey, "");
        ReflectionTestUtils.setField(
                paymentService,
                "serverKey",
                dummyServerKey
        );
        ReflectionTestUtils.setField(
                paymentService,
                "snapUrl",
                "https://app.sandbox.midtrans.com/snap/v1/transaction"
        );
    }

    @Test
    @DisplayName("Webhook valid dengan status settlement harus mengaktifkan status VIP user")
    void testValidSettlementNotificationActivatesPremium() throws Exception {
        UUID userId = UUID.randomUUID();
        String orderId = "VIP-123456";
        String statusCode = "200";
        String grossAmount = "99000.00";
        String validSignature = sha512(orderId + statusCode + grossAmount + dummyServerKey);

        SubscriptionOrderEntity order = new SubscriptionOrderEntity(
                UUID.randomUUID(),
                userId,
                orderId,
                99000L,
                "PENDING",
                "snap",
                "url"
        );
        User user = new User(userId, "Budi", "budi@mail.com", "hash", false);
        when(orderDataRepository.findByOrderId(orderId)).thenReturn(Optional.of(order));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        Map<String, Object> payload = Map.of(
                "order_id", orderId,
                "status_code", statusCode,
                "gross_amount", grossAmount,
                "signature_key", validSignature,
                "transaction_status", "settlement",
                "payment_type", "qris"
        );

        paymentService.handleMidtransNotification(payload);

        assertEquals("SETTLEMENT", order.getStatus());
        assertTrue(user.isPremium());
        verify(orderDataRepository).save(order);
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("Webhook dengan signature palsu harus ditolak dengan SecurityException")
    void testInvalidSignatureThrowsSecurityException() {
        Map<String, Object> payload = Map.of(
                "order_id", "VIP-123456",
                "status_code", "200",
                "gross_amount", "99000.00",
                "signature_key", "SIGNATURE_WRONG",
                "transaction_status", "settlement",
                "payment_type", "qris"
        );

        assertThrows(SecurityException.class, () -> paymentService.handleMidtransNotification(payload));
        verifyNoInteractions(orderDataRepository, userRepository);
    }

    private String sha512(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

}