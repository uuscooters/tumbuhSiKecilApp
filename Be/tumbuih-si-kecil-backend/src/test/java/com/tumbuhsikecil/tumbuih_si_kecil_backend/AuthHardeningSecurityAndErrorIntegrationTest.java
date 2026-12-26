package com.tumbuhsikecil.tumbuih_si_kecil_backend;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.exception.ForbiddenOperationException;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.exception.ResourceNotFoundException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
@Import(AuthHardeningSecurityAndErrorIntegrationTest.ErrorSimulationTestConfig.class)
class AuthHardeningSecurityAndErrorIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${jwt.secret}")
    private String testJwtSecret;

    @Test
    @DisplayName("Startup aplikasi menolak berjalan (fail-fast) apabila secret JWT kosong, hanya spasi, atau kurang dari 32 byte")
    void applicationStartupFailsFastWhenJwtSecretIsBlankOrUnder32Bytes() {
        assertThatThrownBy(() -> startContextWithJwtSecret(""))
                .isInstanceOf(RuntimeException.class);

        assertThatThrownBy(() -> startContextWithJwtSecret(" ".repeat(40)))
                .isInstanceOf(RuntimeException.class);

        assertThatThrownBy(() -> startContextWithJwtSecret("1234567890123456789012345678901"))
                .isInstanceOf(RuntimeException.class);
    }

    private void startContextWithJwtSecret(String jwtSecret) {
        new SpringApplicationBuilder(TumbuihSiKecilBackendApplication.class)
                .web(WebApplicationType.NONE)
                .run("--spring.profiles.active=test", "--jwt.secret=" + jwtSecret)
                .close();
    }

    @Test
    @DisplayName("Access token JWT yang diterbitkan memiliki subjek UUID pengguna dan masa berlaku default 15 menit (900 detik)")
    void issuedAccessTokenHasUuidSubjectAndDefault15MinuteExpiration() throws Exception {
        String email = "jwt-check-" + UUID.randomUUID() + "@example.com";
        String requestBody = """
                {
                  "email": "%s",
                  "password": "Password123!",
                  "fullName": "Ibu Rina"
                }
                """.formatted(email);

        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode data = objectMapper.readTree(result.getResponse().getContentAsString()).path("data");
        String userId = data.path("userId").asString();
        String token = extractTokenField(data);

        assertThat(UUID.fromString(userId)).isNotNull();

        String[] jwtParts = token.split("\\.");
        assertThat(jwtParts).hasSize(3);

        String payloadJson = new String(Base64.getUrlDecoder().decode(jwtParts[1]), StandardCharsets.UTF_8);
        JsonNode claims = objectMapper.readTree(payloadJson);

        assertThat(claims.path("sub").asString()).isEqualTo(userId);
        long iat = claims.path("iat").asLong();
        long exp = claims.path("exp").asLong();
        assertThat(exp - iat).isEqualTo(900L);
    }

    @Test
    @DisplayName("Registrasi menormalisasi email (trim + huruf kecil), mewajibkan password minimal 8 karakter, dan mengembalikan 409 untuk email duplikat")
    void registrationNormalizesEmailEnforcesMin8CharPasswordAndReturns409OnDuplicate() throws Exception {
        String shortPasswordBody = """
                {
                  "email": "shortpass-%s@example.com",
                  "password": "7chars!",
                  "fullName": "Budi Santoso"
                }
                """.formatted(UUID.randomUUID());

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(shortPasswordBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        String uniqueLocalPart = "Ibu.Sari." + UUID.randomUUID();
        String paddedMixedCaseEmail = "   " + uniqueLocalPart + "@Example.COM   ";
        String expectedNormalizedEmail = (uniqueLocalPart + "@example.com").toLowerCase();

        String validRegisterBody = """
                {
                  "email": "%s",
                  "password": "Password123!",
                  "fullName": "Ibu Sari"
                }
                """.formatted(paddedMixedCaseEmail);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRegisterBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value(expectedNormalizedEmail));

        String duplicateVariantBody = """
                {
                  "email": " %s ",
                  "password": "AnotherPassword123!",
                  "fullName": "Ibu Sari Duplikat"
                }
                """.formatted(expectedNormalizedEmail.toUpperCase());

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateVariantBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    @DisplayName("Login menormalisasi email dan mengembalikan 401 dengan pesan identik baik saat email tidak terdaftar maupun saat password salah")
    void loginNormalizesEmailAndReturnsIdentical401MessageForUnknownEmailAndWrongPassword() throws Exception {
        String email = "ibu.login." + UUID.randomUUID() + "@example.com";
        String registerBody = """
                {
                  "email": "%s",
                  "password": "ValidPassword123!",
                  "fullName": "Ibu Dewi"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated());

        String paddedUppercaseLoginBody = """
                {
                  "email": "   %s   ",
                  "password": "ValidPassword123!"
                }
                """.formatted(email.toUpperCase());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(paddedUppercaseLoginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value(email));

        String unknownEmailLoginBody = """
                {
                  "email": "unregistered-%s@example.com",
                  "password": "ValidPassword123!"
                }
                """.formatted(UUID.randomUUID());

        MvcResult unknownEmailResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(unknownEmailLoginBody))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andReturn();

        String wrongPasswordLoginBody = """
                {
                  "email": "%s",
                  "password": "WrongPassword999!"
                }
                """.formatted(email);

        MvcResult wrongPasswordResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(wrongPasswordLoginBody))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andReturn();

        String unknownEmailMessage = objectMapper.readTree(unknownEmailResult.getResponse().getContentAsString())
                .path("message").asString();
        String wrongPasswordMessage = objectMapper.readTree(wrongPasswordResult.getResponse().getContentAsString())
                .path("message").asString();

        assertThat(unknownEmailMessage).isNotBlank();
        assertThat(wrongPasswordMessage).isEqualTo(unknownEmailMessage);
    }

    @Test
    @DisplayName("Endpoint terproteksi bersifat stateless dan mengembalikan JSON 401 konsisten untuk request tanpa token, token rusak, subjek non-UUID, atau token kedaluwarsa")
    void protectedEndpointsAreStatelessAndReturnConsistentJson401ForMissingCorruptOrExpiredTokens() throws Exception {
        mockMvc.perform(get("/api/v1/children"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist("Set-Cookie"))
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").isNotEmpty());

        mockMvc.perform(get("/api/v1/children")
                        .header("Authorization", "Bearer malformed.jwt.token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        SecretKey wrongKey = Keys.hmacShaKeyFor("wrong-signing-key-with-more-than-32-bytes-long!".getBytes(StandardCharsets.UTF_8));
        String wrongSigToken = Jwts.builder()
                .subject(UUID.randomUUID().toString())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60_000L))
                .signWith(wrongKey)
                .compact();

        mockMvc.perform(get("/api/v1/children")
                        .header("Authorization", "Bearer " + wrongSigToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        SecretKey validKey = Keys.hmacShaKeyFor(testJwtSecret.getBytes(StandardCharsets.UTF_8));
        String nonUuidSubToken = Jwts.builder()
                .subject("not-a-valid-uuid")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60_000L))
                .signWith(validKey)
                .compact();

        mockMvc.perform(get("/api/v1/children")
                        .header("Authorization", "Bearer " + nonUuidSubToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        String expiredToken = Jwts.builder()
                .subject(UUID.randomUUID().toString())
                .issuedAt(new Date(System.currentTimeMillis() - 120_000L))
                .expiration(new Date(System.currentTimeMillis() - 60_000L))
                .signWith(validKey)
                .compact();

        mockMvc.perform(get("/api/v1/children")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        // H2 console tertutup tanpa token di luar profil dev
        mockMvc.perform(get("/h2-console"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        // Healthcheck & webhook Midtrans tidak ditahan oleh filter autentikasi JWT
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());

        int webhookStatus = mockMvc.perform(post("/api/v1/payments/midtrans-callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andReturn()
                .getResponse()
                .getStatus();
        // Tidak boleh ditolak oleh SecurityFilterChain (bukan 401 maupun 403 tanpa token)
        assertThat(webhookStatus).isNotIn(401, 403);
    }

    @Test
    @DisplayName("Respons HTTP menyertakan X-Content-Type-Options: nosniff, X-Frame-Options: DENY di luar dev, dan menolak CORS saat daftar origin kosong")
    void httpSecurityAddsSecurityHeadersAndRejectsCrossOriginWhenAllowedOriginsIsEmpty() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"));

        mockMvc.perform(options("/api/v1/auth/login")
                        .header("Origin", "https://evil.example.com")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));

        mockMvc.perform(get("/actuator/health")
                        .header("Origin", "https://evil.example.com"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    @DisplayName("GlobalExceptionHandler memetakan 400 (JSON rusak/param salah), 403, 404, 405, serta menyamarkan error 500 sambil mencatat log server")
    void globalExceptionHandlerMaps4xxCleanlyAndSanitizes500WithoutLeakingInternalDetails(CapturedOutput capturedOutput) throws Exception {
        // 400: Payload JSON rusak tidak membocorkan nama kelas internal Jackson
        MvcResult malformedJsonResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{broken-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andReturn();
        assertThat(malformedJsonResult.getResponse().getContentAsString())
                .doesNotContain("com.tumbuhsikecil")
                .doesNotContain("jackson");

        // 405: Metode HTTP tidak didukung pada endpoint yang ada
        mockMvc.perform(get("/api/v1/auth/login"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.success").value(false));

        String validBearerToken = issueValidAccessToken();

        // 400: Parameter path UUID tidak valid & parameter query wajib hilang & IllegalArgumentException
        mockMvc.perform(get("/api/v1/growth/child/not-a-valid-uuid")
                        .header("Authorization", "Bearer " + validBearerToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        mockMvc.perform(get("/api/v1/test-errors/missing-param")
                        .header("Authorization", "Bearer " + validBearerToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        mockMvc.perform(get("/api/v1/test-errors/illegal-argument")
                        .header("Authorization", "Bearer " + validBearerToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Input tidak memenuhi aturan domain"));

        // 403: Pelanggaran kuota/hak akses (ForbiddenOperationException)
        mockMvc.perform(get("/api/v1/test-errors/forbidden")
                        .header("Authorization", "Bearer " + validBearerToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Kuota akun gratis maksimum 1 profil anak"));

        // 404: Resource domain tidak ditemukan & endpoint tidak ada
        mockMvc.perform(get("/api/v1/test-errors/not-found")
                        .header("Authorization", "Bearer " + validBearerToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Data anak tidak ditemukan"));

        mockMvc.perform(get("/api/v1/endpoint-tidak-ada")
                        .header("Authorization", "Bearer " + validBearerToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));

        // 500: Exception tak terduga disanitasi penuh di HTTP body namun dicatat lengkap di log server
        MvcResult internalErrorResult = mockMvc.perform(get("/api/v1/test-errors/unexpected-500")
                        .header("Authorization", "Bearer " + validBearerToken))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andReturn();

        String responseBody = internalErrorResult.getResponse().getContentAsString();
        assertThat(responseBody)
                .doesNotContain("DB-INTERNAL-SECRET-DETAIL-999")
                .doesNotContain("SELECT password_hash")
                .doesNotContain("RuntimeException")
                .doesNotContain("ErrorSimulationController");

        assertThat(capturedOutput.getAll())
                .contains("DB-INTERNAL-SECRET-DETAIL-999");
    }

    private String issueValidAccessToken() throws Exception {
        String email = "error-test-" + UUID.randomUUID() + "@example.com";
        String registerBody = """
                {
                  "email": "%s",
                  "password": "Password123!",
                  "fullName": "Penguji Error"
                }
                """.formatted(email);

        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode data = objectMapper.readTree(result.getResponse().getContentAsString()).path("data");
        return extractTokenField(data);
    }

    @TestConfiguration
    static class ErrorSimulationTestConfig {

        @RestController
        @RequestMapping("/api/v1/test-errors")
        static class ErrorSimulationController {

            @GetMapping("/missing-param")
            public String missingParam(@RequestParam("requiredFilter") String requiredFilter) {
                return requiredFilter;
            }

            @GetMapping("/illegal-argument")
            public String illegalArgument() {
                throw new IllegalArgumentException("Input tidak memenuhi aturan domain");
            }

            @GetMapping("/forbidden")
            public String forbidden() {
                throw new ForbiddenOperationException("Kuota akun gratis maksimum 1 profil anak");
            }

            @GetMapping("/not-found")
            public String notFound() {
                throw new ResourceNotFoundException("Data anak tidak ditemukan");
            }

            @GetMapping("/unexpected-500")
            public String unexpected500() {
                throw new RuntimeException("SELECT password_hash FROM users WHERE token='DB-INTERNAL-SECRET-DETAIL-999'");
            }
        }
    }

    @Nested
    @SpringBootTest(properties = "cors.allowed-origins=https://app.tumbuhsikecil.id, https://admin.tumbuhsikecil.id")
    @AutoConfigureMockMvc
    @ActiveProfiles("test")
    class ConfiguredCorsIntegrationTest {

        @Autowired
        private MockMvc configuredCorsMockMvc;

        @Test
        @DisplayName("CORS mengizinkan origin yang terdaftar pada konfigurasi dan menolak origin lain")
        void allowsConfiguredOriginsAndRejectsUnlistedOrigins() throws Exception {
            configuredCorsMockMvc.perform(options("/api/v1/auth/login")
                            .header("Origin", "https://app.tumbuhsikecil.id")
                            .header("Access-Control-Request-Method", "POST")
                            .header("Access-Control-Request-Headers", "Authorization,Content-Type"))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Access-Control-Allow-Origin", "https://app.tumbuhsikecil.id"));

            configuredCorsMockMvc.perform(get("/actuator/health")
                            .header("Origin", "https://admin.tumbuhsikecil.id"))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Access-Control-Allow-Origin", "https://admin.tumbuhsikecil.id"));

            configuredCorsMockMvc.perform(options("/api/v1/auth/login")
                            .header("Origin", "https://untrusted.example.com")
                            .header("Access-Control-Request-Method", "POST"))
                    .andExpect(status().isForbidden())
                    .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
        }
    }

    @Nested
    @SpringBootTest
    @AutoConfigureMockMvc
    @ActiveProfiles("dev")
    class DevProfileSecurityIntegrationTest {

        @Autowired
        private MockMvc devMockMvc;

        @Test
        @DisplayName("Profil dev membuka akses konsol H2 tanpa JWT dengan X-Frame-Options SAMEORIGIN dan X-Content-Type-Options nosniff")
        void devProfilePermitsH2ConsoleWithSameOriginFrameHeader() throws Exception {
            int h2Status = devMockMvc.perform(get("/h2-console/"))
                    .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                    .andExpect(header().string("X-Frame-Options", "SAMEORIGIN"))
                    .andReturn()
                    .getResponse()
                    .getStatus();

            assertThat(h2Status).isNotIn(401, 403);
        }
    }

    private String extractTokenField(JsonNode data) {
        String accessToken = data.path("accessToken").asString("");
        return accessToken.isEmpty() ? data.path("token").asString("") : accessToken;
    }
}
