package com.tumbuhsikecil.tumbuih_si_kecil_backend;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.User;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.UserRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.adapter.UserRepositoryImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.mock.http.client.MockClientHttpResponse;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(PaymentControllerIntegrationTest.MidtransStubTestConfig.class)
class PaymentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private StubMidtransHttpHandler midtransStub;

    @Value("${midtrans.server-key}")
    private String serverKey;

    @Value("${midtrans.snap-url}")
    private String snapUrl;

    @BeforeEach
    void resetMidtransStub() {
        midtransStub.reset();
    }

    @Test
    @DisplayName("POST /api/v1/payments/create-transaction mewajibkan JWT, mengirim kontrak Snap (item_details array & Basic Auth), membaca token + fallback snap_token, menyimpan pesanan PENDING, dan menghasilkan orderId bebas benturan")
    void createTransactionSendsValidMidtransSnapContractReadsTokenPersistsPendingOrderAndGeneratesCollisionSafeOrderIds() throws Exception {
        // Tanpa JWT -> 401
        mockMvc.perform(post("/api/v1/payments/create-transaction"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        String email = "vip-buyer-" + UUID.randomUUID() + "@example.com";
        JsonNode session = registerUser(email, "Ibu Ratna");
        String accessToken = session.path("accessToken").asString();
        UUID userId = UUID.fromString(session.path("userId").asString());

        // Respons standar Midtrans Snap API memakai key "token" dan "redirect_url"
        midtransStub.respondWithJson(HttpStatus.CREATED, """
                {
                  "token": "66e4fa55-fdac-4ef9-91b5-733b97d1b862",
                  "redirect_url": "https://app.sandbox.midtrans.com/snap/v2/vtweb/66e4fa55-fdac-4ef9-91b5-733b97d1b862"
                }
                """);

        MvcResult firstTxResult = mockMvc.perform(post("/api/v1/payments/create-transaction")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.grossAmount").value(99000))
                .andExpect(jsonPath("$.data.snapToken").value("66e4fa55-fdac-4ef9-91b5-733b97d1b862"))
                .andExpect(jsonPath("$.data.redirectUrl").value("https://app.sandbox.midtrans.com/snap/v2/vtweb/66e4fa55-fdac-4ef9-91b5-733b97d1b862"))
                .andReturn();

        JsonNode firstTxData = objectMapper.readTree(firstTxResult.getResponse().getContentAsString()).path("data");
        String firstOrderId = firstTxData.path("orderId").asString();
        assertThat(firstOrderId).matches("^VIP-\\d+-[a-f0-9]{8}$");

        // Verifikasi kontrak HTTP keluar ke Midtrans Snap API
        assertThat(midtransStub.recordedRequests()).hasSize(1);
        MockClientHttpRequest outboundReq = midtransStub.recordedRequests().get(0);
        assertThat(outboundReq.getMethod().name()).isEqualTo("POST");
        assertThat(outboundReq.getURI().toString()).isEqualTo(snapUrl);

        String expectedBasicAuth = "Basic " + Base64.getEncoder()
                .encodeToString((serverKey + ":").getBytes(StandardCharsets.UTF_8));
        assertThat(outboundReq.getHeaders().getFirst(HttpHeaders.AUTHORIZATION)).isEqualTo(expectedBasicAuth);

        JsonNode outboundJson = objectMapper.readTree(outboundReq.getBodyAsString(StandardCharsets.UTF_8));
        assertThat(outboundJson.path("transaction_details").path("order_id").asString()).isEqualTo(firstOrderId);
        assertThat(outboundJson.path("transaction_details").path("gross_amount").asLong()).isEqualTo(99000L);
        assertThat(outboundJson.path("customer_details").path("first_name").asString()).isEqualTo("Ibu Ratna");
        assertThat(outboundJson.path("customer_details").path("email").asString()).isEqualTo(email);

        JsonNode itemDetails = outboundJson.path("item_details");
        assertThat(itemDetails.isArray()).isTrue();
        assertThat(itemDetails).hasSize(1);
        assertThat(itemDetails.get(0).path("id").asString()).isEqualTo("VIP_YEARLY");
        assertThat(itemDetails.get(0).path("price").asLong()).isEqualTo(99000L);
        assertThat(itemDetails.get(0).path("quantity").asInt()).isEqualTo(1);
        assertThat(itemDetails.get(0).path("name").asString()).isNotBlank();

        // Verifikasi persistensi pesanan berstatus PENDING di database
        Map<String, Object> savedOrder = jdbcTemplate.queryForMap(
                "SELECT user_id, order_id, gross_amount, status, snap_token, snap_redirect_url, paid_at FROM subscription_orders WHERE order_id = ?",
                firstOrderId
        );
        assertThat(savedOrder.get("user_id")).isEqualTo(userId);
        assertThat(savedOrder.get("gross_amount")).isEqualTo(99000L);
        assertThat(savedOrder.get("status")).isEqualTo("PENDING");
        assertThat(savedOrder.get("snap_token")).isEqualTo("66e4fa55-fdac-4ef9-91b5-733b97d1b862");
        assertThat(savedOrder.get("snap_redirect_url")).isEqualTo("https://app.sandbox.midtrans.com/snap/v2/vtweb/66e4fa55-fdac-4ef9-91b5-733b97d1b862");
        assertThat(savedOrder.get("paid_at")).isNull();

        // Panggilan ke-2 seketika: memverifikasi fallback "snap_token" & keunikan orderId bebas benturan
        midtransStub.respondWithJson(HttpStatus.CREATED, """
                {
                  "snap_token": "fallback-token-999",
                  "redirect_url": "https://app.sandbox.midtrans.com/snap/v2/vtweb/fallback-token-999"
                }
                """);

        MvcResult secondTxResult = mockMvc.perform(post("/api/v1/payments/create-transaction")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.snapToken").value("fallback-token-999"))
                .andReturn();

        String secondOrderId = objectMapper.readTree(secondTxResult.getResponse().getContentAsString())
                .path("data").path("orderId").asString();
        assertThat(secondOrderId)
                .matches("^VIP-\\d+-[a-f0-9]{8}$")
                .isNotEqualTo(firstOrderId);
    }

    @Test
    @DisplayName("POST /api/v1/payments/midtrans-callback menolak payload dengan field wajib hilang/bertipe salah (400) dan menolak signature palsu secara terstruktur (403) tanpa mengaktifkan VIP")
    void webhookRejectsMissingOrMalformedRequiredFieldsWith400AndForgedSignaturesWith403WithoutActivatingVip() throws Exception {
        JsonNode session = registerUser("webhook-sig-" + UUID.randomUUID() + "@example.com", "Ibu Lestari");
        String accessToken = session.path("accessToken").asString();
        String orderId = createPendingOrderViaApi(accessToken);

        // Daftarkan anak pertama (kuota gratis terpakai)
        registerChild(accessToken, "Anak Pertama").andExpect(status().isCreated());

        // 1. Field wajib hilang atau kosong -> 400 Bad Request (bukan 500)
        List<String> incompletePayloads = List.of(
                "{}",
                """
                {"status_code":"200","gross_amount":"99000.00","signature_key":"abc","transaction_status":"settlement"}
                """,
                """
                {"order_id":"%s","status_code":" ","gross_amount":"99000.00","signature_key":"abc","transaction_status":"settlement"}
                """.formatted(orderId),
                """
                {"order_id":"%s","status_code":"200","gross_amount":"","signature_key":"abc","transaction_status":"settlement"}
                """.formatted(orderId),
                """
                {"order_id":"%s","status_code":"200","gross_amount":"99000.00","signature_key":" ","transaction_status":"settlement"}
                """.formatted(orderId),
                """
                {"order_id":"%s","status_code":"200","gross_amount":"99000.00","signature_key":"abc","transaction_status":""}
                """.formatted(orderId),
                // Tipe non-String pada field wajib tidak boleh memicu ClassCastException 500
                """
                {"order_id":12345,"status_code":"200","gross_amount":"99000.00","signature_key":"abc","transaction_status":"settlement"}
                """
        );

        for (String badPayload : incompletePayloads) {
            mockMvc.perform(post("/api/v1/payments/midtrans-callback")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(badPayload))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").isNotEmpty());
        }

        // 2. Signature palsu (panjang berbeda maupun panjang 128-hex sama tetapi beda 1 karakter) -> 403 Forbidden
        String validSig = computeMidtransSignature(orderId, "200", "99000.00");
        char flippedLastChar = validSig.charAt(validSig.length() - 1) == 'a' ? 'b' : 'a';
        String almostValidSig = validSig.substring(0, validSig.length() - 1) + flippedLastChar;

        for (String forgedSig : List.of("forged-short-sig", almostValidSig)) {
            mockMvc.perform(post("/api/v1/payments/midtrans-callback")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "order_id": "%s",
                                      "status_code": "200",
                                      "gross_amount": "99000.00",
                                      "signature_key": "%s",
                                      "transaction_status": "settlement",
                                      "payment_type": "qris"
                                    }
                                    """.formatted(orderId, forgedSig)))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").isNotEmpty());
        }

        // Pesanan tetap PENDING & pengguna tetap ditolak 403 saat mencoba mendaftarkan anak ke-2
        String currentStatus = jdbcTemplate.queryForObject(
                "SELECT status FROM subscription_orders WHERE order_id = ?",
                String.class,
                orderId
        );
        assertThat(currentStatus).isEqualTo("PENDING");
        registerChild(accessToken, "Anak Kedua").andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/v1/payments/midtrans-callback menolak ketidaksesuaian nominal numerik gross_amount (400) dan order_id tidak dikenal (404) meskipun signature valid")
    void webhookRejectsMismatchedOrNonNumericGrossAmountAndUnknownOrderIdEvenWithValidSignature() throws Exception {
        JsonNode session = registerUser("webhook-amount-" + UUID.randomUUID() + "@example.com", "Ibu Maya");
        String accessToken = session.path("accessToken").asString();
        String orderId = createPendingOrderViaApi(accessToken);
        registerChild(accessToken, "Anak Pertama").andExpect(status().isCreated());

        // 1. Nominal lebih kecil ("1000.00") maupun format non-numerik ("invalid-num") dengan signature valid -> 400
        for (String badAmount : List.of("1000.00", "98999.99", "not-a-number")) {
            String sig = computeMidtransSignature(orderId, "200", badAmount);
            mockMvc.perform(post("/api/v1/payments/midtrans-callback")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "order_id": "%s",
                                      "status_code": "200",
                                      "gross_amount": "%s",
                                      "signature_key": "%s",
                                      "transaction_status": "settlement",
                                      "payment_type": "qris"
                                    }
                                    """.formatted(orderId, badAmount, sig)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false));
        }

        // Pesanan tetap PENDING dan akun belum VIP
        String currentStatus = jdbcTemplate.queryForObject(
                "SELECT status FROM subscription_orders WHERE order_id = ?",
                String.class,
                orderId
        );
        assertThat(currentStatus).isEqualTo("PENDING");
        registerChild(accessToken, "Anak Kedua").andExpect(status().isForbidden());

        // 2. order_id tidak ditemukan di database dengan signature valid -> 404 Not Found
        String unknownOrderId = "VIP-9999999999999-deadbeef";
        String unknownOrderSig = computeMidtransSignature(unknownOrderId, "200", "99000.00");
        mockMvc.perform(post("/api/v1/payments/midtrans-callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "order_id": "%s",
                                  "status_code": "200",
                                  "gross_amount": "99000.00",
                                  "signature_key": "%s",
                                  "transaction_status": "settlement",
                                  "payment_type": "qris"
                                }
                                """.formatted(unknownOrderId, unknownOrderSig)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("Webhook mengaktifkan VIP hingga membuka batas >1 anak hanya pada settlement atau capture+accept; menolak VIP pada capture+challenge/deny, expire, dan cancel")
    void webhookActivatesVipAndUnlocksSecondChildOnlyForSettlementOrCaptureAcceptAndBlocksCaptureChallengeDenyExpireCancel() throws Exception {
        // A. Pengguna 1: settlement (format gross_amount "99000" tanpa desimal juga valid) -> aktif VIP & berhasil daftar anak ke-2
        JsonNode qrisUser = registerUser("vip-qris-" + UUID.randomUUID() + "@example.com", "Ibu Nadia");
        String qrisToken = qrisUser.path("accessToken").asString();
        String qrisOrderId = createPendingOrderViaApi(qrisToken);
        registerChild(qrisToken, "Anak 1 Nadia").andExpect(status().isCreated());
        registerChild(qrisToken, "Anak 2 Nadia Sebelum Bayar").andExpect(status().isForbidden());

        String qrisSig = computeMidtransSignature(qrisOrderId, "200", "99000");
        mockMvc.perform(post("/api/v1/payments/midtrans-callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "order_id": "%s",
                                  "status_code": "200",
                                  "gross_amount": "99000",
                                  "signature_key": "%s",
                                  "transaction_status": "settlement",
                                  "payment_type": "qris"
                                }
                                """.formatted(qrisOrderId, qrisSig)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        Map<String, Object> settledQrisOrder = jdbcTemplate.queryForMap(
                "SELECT status, payment_type, paid_at FROM subscription_orders WHERE order_id = ?",
                qrisOrderId
        );
        assertThat(settledQrisOrder.get("status")).isEqualTo("SETTLEMENT");
        assertThat(settledQrisOrder.get("payment_type")).isEqualTo("qris");
        assertThat(settledQrisOrder.get("paid_at")).isNotNull();
        registerChild(qrisToken, "Anak 2 Nadia Setelah VIP").andExpect(status().isCreated());

        // B. Pengguna 2: Kartu Kredit capture + challenge (TIDAK VIP) -> capture + deny (TIDAK VIP) -> pesanan baru capture + accept (AKTIF VIP)
        JsonNode ccUser = registerUser("vip-cc-" + UUID.randomUUID() + "@example.com", "Ibu Putri");
        String ccToken = ccUser.path("accessToken").asString();
        String challengedOrderId = createPendingOrderViaApi(ccToken);
        registerChild(ccToken, "Anak 1 Putri").andExpect(status().isCreated());

        String ccSig = computeMidtransSignature(challengedOrderId, "200", "99000.00");
        mockMvc.perform(post("/api/v1/payments/midtrans-callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "order_id": "%s",
                                  "status_code": "200",
                                  "gross_amount": "99000.00",
                                  "signature_key": "%s",
                                  "transaction_status": "capture",
                                  "fraud_status": "challenge",
                                  "payment_type": "credit_card"
                                }
                                """.formatted(challengedOrderId, ccSig)))
                .andExpect(status().isOk());

        assertThat(jdbcTemplate.queryForObject(
                "SELECT status FROM subscription_orders WHERE order_id = ?",
                String.class,
                challengedOrderId
        )).isEqualTo("CHALLENGE");
        registerChild(ccToken, "Anak 2 Putri Saat Challenge").andExpect(status().isForbidden());

        // capture + deny -> DENIED, tetap tidak mengaktifkan VIP
        mockMvc.perform(post("/api/v1/payments/midtrans-callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "order_id": "%s",
                                  "status_code": "200",
                                  "gross_amount": "99000.00",
                                  "signature_key": "%s",
                                  "transaction_status": "capture",
                                  "fraud_status": "deny",
                                  "payment_type": "credit_card"
                                }
                                """.formatted(challengedOrderId, ccSig)))
                .andExpect(status().isOk());

        assertThat(jdbcTemplate.queryForObject(
                "SELECT status FROM subscription_orders WHERE order_id = ?",
                String.class,
                challengedOrderId
        )).isEqualTo("DENIED");
        registerChild(ccToken, "Anak 2 Putri Saat Denied").andExpect(status().isForbidden());

        // Pesanan baru: capture + accept -> SETTLEMENT & aktif VIP!
        String acceptedOrderId = createPendingOrderViaApi(ccToken);
        String acceptedSig = computeMidtransSignature(acceptedOrderId, "200", "99000.00");
        mockMvc.perform(post("/api/v1/payments/midtrans-callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "order_id": "%s",
                                  "status_code": "200",
                                  "gross_amount": "99000.00",
                                  "signature_key": "%s",
                                  "transaction_status": "capture",
                                  "fraud_status": "accept",
                                  "payment_type": "credit_card"
                                }
                                """.formatted(acceptedOrderId, acceptedSig)))
                .andExpect(status().isOk());

        assertThat(jdbcTemplate.queryForObject(
                "SELECT status FROM subscription_orders WHERE order_id = ?",
                String.class,
                acceptedOrderId
        )).isEqualTo("SETTLEMENT");
        registerChild(ccToken, "Anak 2 Putri Setelah Capture Accept").andExpect(status().isCreated());

        // C. Pengguna 3: expire & cancel memperbarui status pesanan tanpa memberi akses VIP
        JsonNode nonPaidUser = registerUser("vip-expire-cancel-" + UUID.randomUUID() + "@example.com", "Ibu Wulan");
        String nonPaidToken = nonPaidUser.path("accessToken").asString();
        registerChild(nonPaidToken, "Anak 1 Wulan").andExpect(status().isCreated());

        String expiredOrderId = createPendingOrderViaApi(nonPaidToken);
        String expireSig = computeMidtransSignature(expiredOrderId, "407", "99000.00");
        mockMvc.perform(post("/api/v1/payments/midtrans-callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "order_id": "%s",
                                  "status_code": "407",
                                  "gross_amount": "99000.00",
                                  "signature_key": "%s",
                                  "transaction_status": "expire",
                                  "payment_type": "bank_transfer"
                                }
                                """.formatted(expiredOrderId, expireSig)))
                .andExpect(status().isOk());
        assertThat(jdbcTemplate.queryForObject(
                "SELECT status FROM subscription_orders WHERE order_id = ?",
                String.class,
                expiredOrderId
        )).isEqualTo("EXPIRED");

        String cancelledOrderId = createPendingOrderViaApi(nonPaidToken);
        String cancelSig = computeMidtransSignature(cancelledOrderId, "200", "99000.00");
        mockMvc.perform(post("/api/v1/payments/midtrans-callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "order_id": "%s",
                                  "status_code": "200",
                                  "gross_amount": "99000.00",
                                  "signature_key": "%s",
                                  "transaction_status": "cancel",
                                  "payment_type": "gopay"
                                }
                                """.formatted(cancelledOrderId, cancelSig)))
                .andExpect(status().isOk());
        assertThat(jdbcTemplate.queryForObject(
                "SELECT status FROM subscription_orders WHERE order_id = ?",
                String.class,
                cancelledOrderId
        )).isEqualTo("CANCELLED");

        registerChild(nonPaidToken, "Anak 2 Wulan Tanpa Bayar").andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Idempotensi webhook: pengiriman ulang notifikasi untuk pesanan yang sudah SETTLEMENT mengembalikan 200 OK tanpa mengubah paid_at maupun status")
    void duplicateOrOutOfOrderWebhookForAlreadySettledOrderIsHandledIdempotentlyWithoutSideEffects() throws Exception {
        JsonNode session = registerUser("vip-idempotent-" + UUID.randomUUID() + "@example.com", "Ibu Rini");
        String accessToken = session.path("accessToken").asString();
        String orderId = createPendingOrderViaApi(accessToken);
        registerChild(accessToken, "Anak 1 Rini").andExpect(status().isCreated());

        String settlementSig = computeMidtransSignature(orderId, "200", "99000.00");
        String settlementPayload = """
                {
                  "order_id": "%s",
                  "status_code": "200",
                  "gross_amount": "99000.00",
                  "signature_key": "%s",
                  "transaction_status": "settlement",
                  "payment_type": "qris"
                }
                """.formatted(orderId, settlementSig);

        // Pengiriman pertama -> SETTLEMENT
        mockMvc.perform(post("/api/v1/payments/midtrans-callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(settlementPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        Timestamp firstPaidAt = jdbcTemplate.queryForObject(
                "SELECT paid_at FROM subscription_orders WHERE order_id = ?",
                Timestamp.class,
                orderId
        );
        assertThat(firstPaidAt).isNotNull();

        Thread.sleep(25L);

        // Pengiriman ulang identik -> 200 OK idempoten tanpa mengubah paid_at
        mockMvc.perform(post("/api/v1/payments/midtrans-callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(settlementPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Notifikasi expire terlambat untuk pesanan yang sudah SETTLEMENT juga diabaikan secara idempoten
        String lateExpireSig = computeMidtransSignature(orderId, "407", "99000.00");
        mockMvc.perform(post("/api/v1/payments/midtrans-callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "order_id": "%s",
                                  "status_code": "407",
                                  "gross_amount": "99000.00",
                                  "signature_key": "%s",
                                  "transaction_status": "expire",
                                  "payment_type": "qris"
                                }
                                """.formatted(orderId, lateExpireSig)))
                .andExpect(status().isOk());

        Map<String, Object> finalOrder = jdbcTemplate.queryForMap(
                "SELECT status, paid_at FROM subscription_orders WHERE order_id = ?",
                orderId
        );
        assertThat(finalOrder.get("status")).isEqualTo("SETTLEMENT");
        assertThat(finalOrder.get("paid_at")).isEqualTo(firstPaidAt);

        // Akses VIP tetap aktif
        registerChild(accessToken, "Anak 2 Rini").andExpect(status().isCreated());
    }

    @Nested
    @SpringBootTest
    @AutoConfigureMockMvc
    @ActiveProfiles("test")
    @Import({MidtransStubTestConfig.class, UserSaveFaultTestConfig.class})
    class AtomicWebhookRollbackIntegrationTest {

        @Autowired
        private MockMvc txMockMvc;

        @Autowired
        private ObjectMapper txObjectMapper;

        @Autowired
        private JdbcTemplate txJdbcTemplate;

        @Autowired
        private FaultInjectingUserRepository faultInjectingUserRepository;

        @AfterEach
        void disarmFault() {
            faultInjectingUserRepository.disarm();
        }

        @Test
        @DisplayName("Atomisitas @Transactional: kegagalan saat menyimpan aktivasi VIP pengguna membatalkan perubahan status SETTLEMENT pesanan sehingga retry berikutnya tetap berhasil")
        void failureDuringUserVipUpgradeRollsBackOrderSettlementAtomicallyAndAllowsCleanWebhookRetry() throws Exception {
            String registerBody = """
                    {
                      "email": "vip-tx-rollback-%s@example.com",
                      "password": "Password123!",
                      "fullName": "Ibu Citra"
                    }
                    """.formatted(UUID.randomUUID());

            MvcResult regResult = txMockMvc.perform(post("/api/v1/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(registerBody))
                    .andExpect(status().isCreated())
                    .andReturn();

            String accessToken = txObjectMapper.readTree(regResult.getResponse().getContentAsString())
                    .path("data").path("accessToken").asString();

            MvcResult txResult = txMockMvc.perform(post("/api/v1/payments/create-transaction")
                            .header("Authorization", "Bearer " + accessToken))
                    .andExpect(status().isOk())
                    .andReturn();

            String orderId = txObjectMapper.readTree(txResult.getResponse().getContentAsString())
                    .path("data").path("orderId").asString();

            String sig = computeMidtransSignature(orderId, "200", "99000.00");
            String webhookPayload = """
                    {
                      "order_id": "%s",
                      "status_code": "200",
                      "gross_amount": "99000.00",
                      "signature_key": "%s",
                      "transaction_status": "settlement",
                      "payment_type": "qris"
                    }
                    """.formatted(orderId, sig);

            faultInjectingUserRepository.armNextPremiumSaveFailure();

            MvcResult failedWebhook = txMockMvc.perform(post("/api/v1/payments/midtrans-callback")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(webhookPayload))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.success").value(false))
                    .andReturn();

            assertThat(failedWebhook.getResponse().getContentAsString())
                    .doesNotContain("SIMULATED_USER_VIP_SAVE_FAILURE_555");

            // Status pesanan WAJIB ter-rollback kembali ke PENDING (tidak terjebak di SETTLEMENT tanpa VIP)
            Map<String, Object> rolledBackOrder = txJdbcTemplate.queryForMap(
                    "SELECT status, paid_at FROM subscription_orders WHERE order_id = ?",
                    orderId
            );
            assertThat(rolledBackOrder.get("status")).isEqualTo("PENDING");
            assertThat(rolledBackOrder.get("paid_at")).isNull();

            // Ketika Midtrans melakukan retry webhook setelah gangguan DB pulih, pesanan & VIP aktif secara utuh
            txMockMvc.perform(post("/api/v1/payments/midtrans-callback")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(webhookPayload))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));

            assertThat(txJdbcTemplate.queryForObject(
                    "SELECT status FROM subscription_orders WHERE order_id = ?",
                    String.class,
                    orderId
            )).isEqualTo("SETTLEMENT");
        }
    }

    @TestConfiguration
    static class UserSaveFaultTestConfig {

        @Bean
        @Primary
        public FaultInjectingUserRepository faultInjectingUserRepository(UserRepositoryImpl delegate) {
            return new FaultInjectingUserRepository(delegate);
        }
    }

    static class FaultInjectingUserRepository implements UserRepository {

        private final UserRepositoryImpl delegate;
        private final AtomicBoolean failNextPremiumSave = new AtomicBoolean(false);

        FaultInjectingUserRepository(UserRepositoryImpl delegate) {
            this.delegate = delegate;
        }

        void armNextPremiumSaveFailure() {
            failNextPremiumSave.set(true);
        }

        void disarm() {
            failNextPremiumSave.set(false);
        }

        @Override
        public User save(User user) {
            if (user.isPremium() && failNextPremiumSave.compareAndSet(true, false)) {
                throw new RuntimeException("SIMULATED_USER_VIP_SAVE_FAILURE_555");
            }
            return delegate.save(user);
        }

        @Override
        public Optional<User> findById(UUID id) {
            return delegate.findById(id);
        }

        @Override
        public Optional<User> findByEmail(String email) {
            return delegate.findByEmail(email);
        }

        @Override
        public boolean existsByEmail(String email) {
            return delegate.existsByEmail(email);
        }
    }

    private String createPendingOrderViaApi(String accessToken) throws Exception {
        MvcResult txResult = mockMvc.perform(post("/api/v1/payments/create-transaction")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(txResult.getResponse().getContentAsString())
                .path("data").path("orderId").asString();
    }

    private org.springframework.test.web.servlet.ResultActions registerChild(String accessToken, String childName) throws Exception {
        return mockMvc.perform(post("/api/v1/children")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "name": "%s",
                          "gender": "GIRL",
                          "dateOfBirth": "%s"
                        }
                        """.formatted(childName, LocalDate.now().minusMonths(3))));
    }

    private String computeMidtransSignature(String orderId, String statusCode, String grossAmount) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] digest = md.digest((orderId + statusCode + grossAmount + serverKey).getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private JsonNode registerUser(String email, String fullName) throws Exception {
        String registerBody = """
                {
                  "email": "%s",
                  "password": "Password123!",
                  "fullName": "%s"
                }
                """.formatted(email, fullName);

        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).path("data");
    }

    @TestConfiguration
    static class MidtransStubTestConfig {

        @Bean
        public StubMidtransHttpHandler stubMidtransHttpHandler() {
            return new StubMidtransHttpHandler();
        }

        @Bean
        @Primary
        public RestClient.Builder stubRestClientBuilder(StubMidtransHttpHandler handler) {
            return RestClient.builder().requestFactory(handler.requestFactory());
        }
    }

    static class StubMidtransHttpHandler {

        private record StubResponse(HttpStatus status, String jsonBody) {}

        private final List<MockClientHttpRequest> requests = new CopyOnWriteArrayList<>();
        private final AtomicReference<StubResponse> nextResponse = new AtomicReference<>(
                new StubResponse(HttpStatus.CREATED, """
                        {"token":"default-snap-token","redirect_url":"https://app.sandbox.midtrans.com/snap/v2/vtweb/default-snap-token"}
                        """)
        );

        void reset() {
            requests.clear();
            respondWithJson(HttpStatus.CREATED, """
                    {"token":"default-snap-token","redirect_url":"https://app.sandbox.midtrans.com/snap/v2/vtweb/default-snap-token"}
                    """);
        }

        void respondWithJson(HttpStatus status, String jsonBody) {
            nextResponse.set(new StubResponse(status, jsonBody));
        }

        List<MockClientHttpRequest> recordedRequests() {
            return requests;
        }

        ClientHttpRequestFactory requestFactory() {
            return (uri, httpMethod) -> {
                MockClientHttpRequest request = new MockClientHttpRequest(httpMethod, uri);
                StubResponse planned = nextResponse.get();
                MockClientHttpResponse response = new MockClientHttpResponse(
                        planned.jsonBody().getBytes(StandardCharsets.UTF_8),
                        planned.status()
                );
                response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                request.setResponse(response);
                requests.add(request);
                return request;
            };
        }
    }
}
