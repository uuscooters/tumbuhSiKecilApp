package com.tumbuhsikecil.tumbuih_si_kecil_backend;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.config.ScheduledTask;
import org.springframework.scheduling.config.ScheduledTaskHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.HexFormat;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(RefreshTokenRotationLogoutAndRateLimitIntegrationTest.MutableClockTestConfig.class)
class RefreshTokenRotationLogoutAndRateLimitIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MutableClock mutableClock;

    @Autowired
    private ObjectProvider<ScheduledTaskHolder> scheduledTaskHolderProvider;

    @BeforeEach
    void resetClock() {
        mutableClock.reset();
    }

    @Test
    @DisplayName("Registrasi dan login mengembalikan accessToken, refreshToken, token kompatibel, expiresInSeconds, profil user, serta hanya menyimpan hash SHA-256 di database")
    void registerAndLoginReturnDualTokensWithUserProfileAndPersistOnlySha256Hash() throws Exception {
        String email = "dual-token-" + UUID.randomUUID() + "@example.com";
        String registerBody = """
                {
                  "email": "%s",
                  "password": "Password123!",
                  "fullName": "Ibu Nisa"
                }
                """.formatted(email);

        MvcResult registerResult = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.expiresInSeconds").value(900))
                .andExpect(jsonPath("$.data.userId").isNotEmpty())
                .andExpect(jsonPath("$.data.email").value(email))
                .andExpect(jsonPath("$.data.fullName").value("Ibu Nisa"))
                .andExpect(jsonPath("$.data.isPremium").value(false))
                .andReturn();

        JsonNode regData = objectMapper.readTree(registerResult.getResponse().getContentAsString()).path("data");
        String regAccessToken = regData.path("accessToken").asString();
        String regRefreshToken = regData.path("refreshToken").asString();
        assertThat(regData.path("token").asString()).isEqualTo(regAccessToken);
        assertThat(regRefreshToken).isNotEqualTo(regAccessToken);

        mockMvc.perform(get("/api/v1/children")
                        .header("Authorization", "Bearer " + regAccessToken))
                .andExpect(status().isOk());

        Integer rawCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM refresh_tokens WHERE token_hash = ?",
                Integer.class,
                regRefreshToken
        );
        assertThat(rawCount).isZero();

        String expectedHash = sha256Hex(regRefreshToken);
        Integer hashCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM refresh_tokens WHERE token_hash = ? AND revoked = FALSE",
                Integer.class,
                expectedHash
        );
        assertThat(hashCount).isEqualTo(1);

        String loginBody = """
                {
                  "email": "%s",
                  "password": "Password123!"
                }
                """.formatted(email);

        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.expiresInSeconds").value(900))
                .andExpect(jsonPath("$.data.email").value(email))
                .andExpect(jsonPath("$.data.fullName").value("Ibu Nisa"))
                .andExpect(jsonPath("$.data.isPremium").value(false))
                .andReturn();

        JsonNode loginData = objectMapper.readTree(loginResult.getResponse().getContentAsString()).path("data");
        String loginAccessToken = loginData.path("accessToken").asString();
        String loginRefreshToken = loginData.path("refreshToken").asString();
        assertThat(loginData.path("token").asString()).isEqualTo(loginAccessToken);
        assertThat(loginRefreshToken).isNotEqualTo(regRefreshToken);

        Integer loginHashCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM refresh_tokens WHERE token_hash = ? AND revoked = FALSE",
                Integer.class,
                sha256Hex(loginRefreshToken)
        );
        assertThat(loginHashCount).isEqualTo(1);
    }

    @Test
    @DisplayName("POST /api/v1/auth/refresh merotasi refresh token lama menjadi pasangan accessToken & refreshToken baru, serta menolak token tidak dikenal (401) atau kosong (400)")
    void refreshRotatesTokenPairAndRejectsUnknownOrBlankTokens() throws Exception {
        String email = "rotate-" + UUID.randomUUID() + "@example.com";
        JsonNode initialSession = registerUser(email, "Ibu Maya");
        String accessToken1 = initialSession.path("accessToken").asString();
        String refreshToken1 = initialSession.path("refreshToken").asString();
        String userId = initialSession.path("userId").asString();

        MvcResult refreshResult = mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(refreshToken1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.expiresInSeconds").value(900))
                .andExpect(jsonPath("$.data.userId").value(userId))
                .andExpect(jsonPath("$.data.email").value(email))
                .andExpect(jsonPath("$.data.fullName").value("Ibu Maya"))
                .andExpect(jsonPath("$.data.isPremium").value(false))
                .andReturn();

        JsonNode rotatedData = objectMapper.readTree(refreshResult.getResponse().getContentAsString()).path("data");
        String accessToken2 = rotatedData.path("accessToken").asString();
        String refreshToken2 = rotatedData.path("refreshToken").asString();

        assertThat(accessToken2).isNotEqualTo(accessToken1);
        assertThat(refreshToken2).isNotEqualTo(refreshToken1);
        assertThat(rotatedData.path("token").asString()).isEqualTo(accessToken2);

        // Access token baru valid pada endpoint terproteksi
        mockMvc.perform(get("/api/v1/children")
                        .header("Authorization", "Bearer " + accessToken2))
                .andExpect(status().isOk());

        // Refresh token baru hasil rotasi dapat dirotasi lagi secara sah
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(refreshToken2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Refresh token yang tidak dikenal ditolak 401
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "unrecognized-random-refresh-token-xyz"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        // Refresh token kosong ditolak 400
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "   "
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("POST /api/v1/auth/refresh menolak refresh token yang sudah melewati masa berlaku 30 hari dengan status 401")
    void expiredRefreshTokenIsRejectedWith401() throws Exception {
        String email = "expired-rt-" + UUID.randomUUID() + "@example.com";
        JsonNode session = registerUser(email, "Pak Andi");
        String refreshToken = session.path("refreshToken").asString();

        // Majukan waktu melewati 30 hari masa berlaku refresh token
        mutableClock.advance(Duration.ofDays(30).plusSeconds(1));

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(refreshToken)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("Deteksi reuse refresh token: pengiriman ulang token yang sudah dicabut mencabut seluruh sesi aktif milik user tersebut tanpa ter-rollback oleh 401")
    void reusingRevokedRefreshTokenRevokesAllActiveSessionsForUserWithoutRollingBack() throws Exception {
        String compromisedEmail = "reuse-victim-" + UUID.randomUUID() + "@example.com";
        JsonNode deviceASession1 = registerUser(compromisedEmail, "Ibu Lestari");
        String refreshA1 = deviceASession1.path("refreshToken").asString();

        // Sesi perangkat kedua milik pengguna yang sama
        MvcResult deviceBLogin = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "Password123!"
                                }
                                """.formatted(compromisedEmail)))
                .andExpect(status().isOk())
                .andReturn();
        String refreshB1 = objectMapper.readTree(deviceBLogin.getResponse().getContentAsString())
                .path("data").path("refreshToken").asString();

        // Sesi pengguna lain yang tidak boleh ikut terdampak
        JsonNode otherUserSession = registerUser("unrelated-" + UUID.randomUUID() + "@example.com", "Pak Budi");
        String otherUserRefresh = otherUserSession.path("refreshToken").asString();

        // Perangkat A merotasi refreshA1 -> menerbitkan refreshA2 dan mencabut refreshA1
        MvcResult rotationResult = mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(refreshA1)))
                .andExpect(status().isOk())
                .andReturn();
        String refreshA2 = objectMapper.readTree(rotationResult.getResponse().getContentAsString())
                .path("data").path("refreshToken").asString();

        // Penyerang (atau replay) mencoba memakai kembali refreshA1 yang sudah berstatus revoked -> ditolak 401
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(refreshA1)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        // Seluruh refresh token aktif milik pengguna tersebut (baik refreshA2 maupun refreshB1) harus sudah ikut dicabut (tidak ter-rollback)
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(refreshA2)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(refreshB1)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        // Pengguna lain tetap dapat memperbarui sesinya secara normal
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(otherUserRefresh)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("POST /api/v1/auth/logout mencabut refresh token yang diberikan tanpa memutus sesi perangkat lain, bersifat idempoten, dan menolak token kosong (400)")
    void logoutRevokesProvidedRefreshTokenWithoutAffectingOtherActiveDevices() throws Exception {
        String email = "logout-user-" + UUID.randomUUID() + "@example.com";
        JsonNode deviceASession = registerUser(email, "Ibu Ratna");
        String refreshDeviceA = deviceASession.path("refreshToken").asString();

        MvcResult deviceBLogin = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "Password123!"
                                }
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andReturn();
        String refreshDeviceB = objectMapper.readTree(deviceBLogin.getResponse().getContentAsString())
                .path("data").path("refreshToken").asString();

        // Logout pada perangkat A
        mockMvc.perform(post("/api/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(refreshDeviceA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Logout ulang bersifat idempoten (tetap 200 OK)
        mockMvc.perform(post("/api/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(refreshDeviceA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Perangkat B masih tetap aktif dan dapat melakukan refresh sebelum ada penyalahgunaan token perangkat A
        MvcResult deviceBRefresh = mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(refreshDeviceB)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn();
        String refreshDeviceB2 = objectMapper.readTree(deviceBRefresh.getResponse().getContentAsString())
                .path("data").path("refreshToken").asString();

        // Token perangkat A yang sudah logout tidak dapat dipakai untuk memperbarui sesi (401)
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(refreshDeviceA)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        // Dan karena token yang sudah dicabut tadi dicoba dipakai ulang di /refresh, reuse detection ikut mencabut refreshDeviceB2
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(refreshDeviceB2)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        // Payload logout kosong ditolak 400
        mockMvc.perform(post("/api/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("Pembersihan terjadwal (@EnableScheduling) menghapus refresh token yang sudah kedaluwarsa dan mempertahankan token yang masih aktif")
    void scheduledCleanupPurgesExpiredRefreshTokensWhileKeepingActiveOnes() throws Exception {
        JsonNode expiredSession = registerUser("cleanup-old-" + UUID.randomUUID() + "@example.com", "Pak Hendra");
        String oldRefreshToken = expiredSession.path("refreshToken").asString();
        String oldHash = sha256Hex(oldRefreshToken);

        // Majukan waktu 31 hari sehingga oldRefreshToken melewati batas kedaluwarsa 30 hari
        mutableClock.advance(Duration.ofDays(31));

        // Terbitkan sesi baru pada waktu saat ini (belum kedaluwarsa)
        JsonNode freshSession = registerUser("cleanup-fresh-" + UUID.randomUUID() + "@example.com", "Ibu Wulan");
        String freshRefreshToken = freshSession.path("refreshToken").asString();
        String freshHash = sha256Hex(freshRefreshToken);

        ScheduledTaskHolder holder = scheduledTaskHolderProvider.getIfAvailable();
        assertThat(holder).as("@EnableScheduling harus aktif dan mendaftarkan ScheduledTaskHolder").isNotNull();
        assertThat(holder.getScheduledTasks()).isNotEmpty();

        for (ScheduledTask scheduledTask : holder.getScheduledTasks()) {
            scheduledTask.getTask().getRunnable().run();
        }

        Integer expiredRowCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM refresh_tokens WHERE token_hash = ?",
                Integer.class,
                oldHash
        );
        assertThat(expiredRowCount).isZero();

        Integer activeRowCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM refresh_tokens WHERE token_hash = ?",
                Integer.class,
                freshHash
        );
        assertThat(activeRowCount).isEqualTo(1);

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(freshRefreshToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Nested
    @SpringBootTest(properties = {
            "rate-limit.auth.max-requests=3",
            "rate-limit.auth.window-seconds=60",
            "server.forward-headers-strategy=NONE"
    })
    @AutoConfigureMockMvc
    @ActiveProfiles("test")
    @Import(MutableClockTestConfig.class)
    class DirectIpAuthRateLimitingIntegrationTest {

        @Autowired
        private MockMvc rateLimitedMockMvc;

        @Autowired
        private MutableClock rateLimitClock;

        @BeforeEach
        void resetRateLimitClock() {
            rateLimitClock.reset();
        }

        @Test
        @DisplayName("Permintaan ke /api/v1/auth/** melampaui kuota jendela waktu mengembalikan 429 JSON terstruktur per IP, mengabaikan X-Forwarded-For palsu saat NONE, dan pulih setelah jendela waktu lewat")
        void enforcesPerIpRateLimitOnAuthEndpointsAndResetsAfterWindow() throws Exception {
            String loginPayload = """
                    {
                      "email": "ratelimit@example.com",
                      "password": "WrongPassword123!"
                    }
                    """;

            // 3 permintaan pertama dari IP 198.51.100.25 pada berbagai endpoint /api/v1/auth/** masih diizinkan masuk
            rateLimitedMockMvc.perform(post("/api/v1/auth/login")
                            .with(req -> {
                                req.setRemoteAddr("198.51.100.25");
                                return req;
                            })
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginPayload))
                    .andExpect(status().isUnauthorized());

            rateLimitedMockMvc.perform(post("/api/v1/auth/refresh")
                            .with(req -> {
                                req.setRemoteAddr("198.51.100.25");
                                return req;
                            })
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "refreshToken": "unknown-token"
                                    }
                                    """))
                    .andExpect(status().isUnauthorized());

            rateLimitedMockMvc.perform(post("/api/v1/auth/logout")
                            .with(req -> {
                                req.setRemoteAddr("198.51.100.25");
                                return req;
                            })
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "refreshToken": "unknown-token"
                                    }
                                    """))
                    .andExpect(status().isOk());

            // Permintaan ke-4 dari IP 198.51.100.25 ditolak 429 meskipun mencoba memalsukan X-Forwarded-For (karena strategy=NONE)
            rateLimitedMockMvc.perform(post("/api/v1/auth/login")
                            .with(req -> {
                                req.setRemoteAddr("198.51.100.25");
                                return req;
                            })
                            .header("X-Forwarded-For", "203.0.113.99")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginPayload))
                    .andExpect(status().isTooManyRequests())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(header().exists("Retry-After"))
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").isNotEmpty())
                    .andExpect(jsonPath("$.timeStamp").isNotEmpty());

            // IP lain (198.51.100.26) tidak ikut terblokir
            rateLimitedMockMvc.perform(post("/api/v1/auth/login")
                            .with(req -> {
                                req.setRemoteAddr("198.51.100.26");
                                return req;
                            })
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginPayload))
                    .andExpect(status().isUnauthorized());

            // Endpoint di luar /api/v1/auth/** tidak ikut terblokir oleh rate limiter auth
            rateLimitedMockMvc.perform(get("/actuator/health")
                            .with(req -> {
                                req.setRemoteAddr("198.51.100.25");
                                return req;
                            }))
                    .andExpect(status().isOk());

            // Setelah jendela waktu 60 detik berlalu, IP 198.51.100.25 dapat mengakses kembali
            rateLimitClock.advance(Duration.ofSeconds(61));

            rateLimitedMockMvc.perform(post("/api/v1/auth/login")
                            .with(req -> {
                                req.setRemoteAddr("198.51.100.25");
                                return req;
                            })
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginPayload))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @SpringBootTest(properties = {
            "rate-limit.auth.max-requests=2",
            "rate-limit.auth.window-seconds=60",
            "server.forward-headers-strategy=FRAMEWORK"
    })
    @AutoConfigureMockMvc
    @ActiveProfiles("test")
    class ForwardedHeadersProxyRateLimitingIntegrationTest {

        @Autowired
        private MockMvc proxyMockMvc;

        @Test
        @DisplayName("Dengan server.forward-headers-strategy=FRAMEWORK, rate limiter memisahkan kuota berdasarkan IP klien asli pada X-Forwarded-For di balik reverse proxy yang sama")
        void isolatesClientRateLimitBucketsUsingForwardedHeadersBehindReverseProxy() throws Exception {
            String loginPayload = """
                    {
                      "email": "proxy-user@example.com",
                      "password": "WrongPassword123!"
                    }
                    """;

            // Klien A (203.0.113.10) melalui reverse proxy 10.0.0.10 menghabiskan kuota 2 request
            for (int i = 0; i < 2; i++) {
                proxyMockMvc.perform(post("/api/v1/auth/login")
                                .with(req -> {
                                    req.setRemoteAddr("10.0.0.10");
                                    return req;
                                })
                                .header("X-Forwarded-For", "203.0.113.10")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginPayload))
                        .andExpect(status().isUnauthorized());
            }

            // Request ke-3 Klien A ditolak 429
            proxyMockMvc.perform(post("/api/v1/auth/login")
                            .with(req -> {
                                req.setRemoteAddr("10.0.0.10");
                                return req;
                            })
                            .header("X-Forwarded-For", "203.0.113.10")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginPayload))
                    .andExpect(status().isTooManyRequests())
                    .andExpect(jsonPath("$.success").value(false));

            // Klien B (203.0.113.20) yang masuk melalui IP reverse proxy yang SAMA (10.0.0.10) tetap memiliki kuota sendiri dan tidak terblokir
            for (int i = 0; i < 2; i++) {
                proxyMockMvc.perform(post("/api/v1/auth/login")
                                .with(req -> {
                                    req.setRemoteAddr("10.0.0.10");
                                    return req;
                                })
                                .header("X-Forwarded-For", "203.0.113.20")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginPayload))
                        .andExpect(status().isUnauthorized());
            }

            // Request ke-3 Klien B baru ditolak 429
            proxyMockMvc.perform(post("/api/v1/auth/login")
                            .with(req -> {
                                req.setRemoteAddr("10.0.0.10");
                                return req;
                            })
                            .header("X-Forwarded-For", "203.0.113.20")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginPayload))
                    .andExpect(status().isTooManyRequests())
                    .andExpect(jsonPath("$.success").value(false));
        }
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

    private static String sha256Hex(String rawToken) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hashed = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(hashed);
    }

    @TestConfiguration
    static class MutableClockTestConfig {
        @Bean
        @Primary
        public MutableClock mutableClock() {
            return new MutableClock();
        }
    }

    static class MutableClock extends Clock {
        private final AtomicReference<Duration> offset = new AtomicReference<>(Duration.ZERO);
        private final ZoneId zone;

        MutableClock() {
            this(ZoneId.systemDefault());
        }

        private MutableClock(ZoneId zone) {
            this.zone = zone;
        }

        void advance(Duration duration) {
            offset.updateAndGet(current -> current.plus(duration));
        }

        void reset() {
            offset.set(Duration.ZERO);
        }

        @Override
        public ZoneId getZone() {
            return zone;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            MutableClock copy = new MutableClock(zone);
            copy.offset.set(this.offset.get());
            return copy;
        }

        @Override
        public Instant instant() {
            return Instant.now().plus(offset.get());
        }
    }
}
