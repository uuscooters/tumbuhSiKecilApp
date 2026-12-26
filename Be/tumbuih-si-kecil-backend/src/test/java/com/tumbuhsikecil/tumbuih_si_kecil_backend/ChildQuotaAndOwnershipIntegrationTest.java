package com.tumbuhsikecil.tumbuih_si_kecil_backend;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.ChildVaccineSchedule;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.ChildVaccineRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.adapter.ChildVaccineRepositoryImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ChildQuotaAndOwnershipIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("Pengguna non-VIP dapat mendaftarkan 1 anak beserta 18 jadwal vaksin IDAI otomatis, ditolak 403 saat menambah anak ke-2, dan dapat menambah anak ke-2 setelah menjadi VIP")
    void nonVipUserCanRegisterOneChildWith18IdaiVaccinesGets403OnSecondAndUnlocksAfterVipUpgrade() throws Exception {
        JsonNode session = registerUser("parent-quota-" + UUID.randomUUID() + "@example.com", "Ibu Kartika");
        String accessToken = session.path("accessToken").asString();
        String userId = session.path("userId").asString();

        LocalDate firstDob = LocalDate.now().minusMonths(2);
        String firstChildPayload = """
                {
                  "name": "Bima Pratama",
                  "gender": "BOY",
                  "dateOfBirth": "%s",
                  "photoUrl": "https://example.com/bima.jpg"
                }
                """.formatted(firstDob);

        MvcResult firstChildResult = mockMvc.perform(post("/api/v1/children")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstChildPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").isNotEmpty())
                .andExpect(jsonPath("$.data.userId").value(userId))
                .andExpect(jsonPath("$.data.name").value("Bima Pratama"))
                .andExpect(jsonPath("$.data.gender").value("BOY"))
                .andExpect(jsonPath("$.data.dateOfBirth").value(firstDob.toString()))
                .andReturn();

        String firstChildId = objectMapper.readTree(firstChildResult.getResponse().getContentAsString())
                .path("data").path("id").asString();

        // 18 jadwal vaksin dasar IDAI otomatis terbuat dan terurut berdasarkan dueDate
        MvcResult vaccinesResult = mockMvc.perform(get("/api/v1/immunizations/child/" + firstChildId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(18))
                .andReturn();

        JsonNode schedules = objectMapper.readTree(vaccinesResult.getResponse().getContentAsString()).path("data");
        assertThat(schedules.get(0).path("vaccineName").asString()).isEqualTo("Hepatitis B 0");
        assertThat(schedules.get(0).path("recommendedAgeInMonth").asInt()).isEqualTo(0);
        assertThat(schedules.get(0).path("dueDate").asString()).isEqualTo(firstDob.toString());
        assertThat(schedules.get(17).path("recommendedAgeInMonth").asInt()).isEqualTo(18);
        assertThat(schedules.get(17).path("dueDate").asString()).isEqualTo(firstDob.plusMonths(18).toString());

        // Percobaan mendaftarkan anak ke-2 saat akun belum VIP harus ditolak dengan 403 terstruktur
        LocalDate secondDob = LocalDate.now().minusMonths(1);
        String secondChildPayload = """
                {
                  "name": "Citra Kirana",
                  "gender": "GIRL",
                  "dateOfBirth": "%s"
                }
                """.formatted(secondDob);

        mockMvc.perform(post("/api/v1/children")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(secondChildPayload))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.timeStamp").isNotEmpty());

        // Daftar anak tetap hanya 1 profil
        mockMvc.perform(get("/api/v1/children")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(firstChildId));

        // Setelah akun diaktifkan menjadi VIP, pengguna dapat mendaftarkan anak ke-2 beserta 18 jadwal vaksinnya
        jdbcTemplate.update("UPDATE users SET is_premium = TRUE WHERE id = ?", UUID.fromString(userId));

        MvcResult secondChildResult = mockMvc.perform(post("/api/v1/children")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(secondChildPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.userId").value(userId))
                .andExpect(jsonPath("$.data.name").value("Citra Kirana"))
                .andReturn();

        String secondChildId = objectMapper.readTree(secondChildResult.getResponse().getContentAsString())
                .path("data").path("id").asString();

        mockMvc.perform(get("/api/v1/children")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));

        mockMvc.perform(get("/api/v1/immunizations/child/" + secondChildId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(18));
    }

    @Test
    @DisplayName("Pemilik anak dapat mencatat & membaca riwayat pertumbuhan WHO secara kronologis serta menyelesaikan jadwal imunisasi")
    void whoGrowthAndImmunizationLifecycleWorksEndToEndForChildOwner() throws Exception {
        JsonNode ownerSession = registerUser("owner-lifecycle-" + UUID.randomUUID() + "@example.com", "Ibu Sari");
        String ownerToken = ownerSession.path("accessToken").asString();

        LocalDate dob = LocalDate.now().minusMonths(6);
        MvcResult childCreate = mockMvc.perform(post("/api/v1/children")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Damar",
                                  "gender": "BOY",
                                  "dateOfBirth": "%s"
                                }
                                """.formatted(dob)))
                .andExpect(status().isCreated())
                .andReturn();

        String childId = objectMapper.readTree(childCreate.getResponse().getContentAsString())
                .path("data").path("id").asString();

        // Pengukuran usia 6 bulan (dicatat lebih dulu untuk memverifikasi pengurutan measurementDate ASC)
        mockMvc.perform(post("/api/v1/growth")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "childId": "%s",
                                  "measurementDate": "%s",
                                  "weightKg": 7.93,
                                  "heightCm": 67.62,
                                  "headCircumferenceCm": 43.30,
                                  "notes": "Kontrol 6 bulan"
                                }
                                """.formatted(childId, dob.plusMonths(6))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.ageInMonths").value(6))
                .andExpect(jsonPath("$.data.weightForAgeStatus").value("Gizi Baik / Normal"))
                .andExpect(jsonPath("$.data.heightForAgeStatus").value("Normal"));

        // Pengukuran saat lahir (0 bulan) tepat di median referensi WHO anak laki-laki (3.35 kg, 49.88 cm)
        MvcResult birthGrowthResult = mockMvc.perform(post("/api/v1/growth")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "childId": "%s",
                                  "measurementDate": "%s",
                                  "weightKg": 3.35,
                                  "heightCm": 49.88,
                                  "headCircumferenceCm": 34.50,
                                  "notes": "Pengukuran lahir"
                                }
                                """.formatted(childId, dob)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.childId").value(childId))
                .andExpect(jsonPath("$.data.ageInMonths").value(0))
                .andExpect(jsonPath("$.data.weightForAgeStatus").value("Gizi Baik / Normal"))
                .andExpect(jsonPath("$.data.heightForAgeStatus").value("Normal"))
                .andReturn();

        JsonNode birthGrowth = objectMapper.readTree(birthGrowthResult.getResponse().getContentAsString()).path("data");
        assertThat(birthGrowth.path("weightForAgeZScore").asDouble()).isCloseTo(0.0, within(0.05));
        assertThat(birthGrowth.path("heightForAgeZScore").asDouble()).isCloseTo(0.0, within(0.05));

        // Riwayat pertumbuhan terurut kronologis berdasarkan measurementDate ASC (0 bulan lalu 6 bulan)
        mockMvc.perform(get("/api/v1/growth/child/" + childId)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].ageInMonths").value(0))
                .andExpect(jsonPath("$.data[0].notes").value("Pengukuran lahir"))
                .andExpect(jsonPath("$.data[1].ageInMonths").value(6))
                .andExpect(jsonPath("$.data[1].notes").value("Kontrol 6 bulan"));

        // Jadwal vaksin 0 bulan yang sudah lewat dievaluasi OVERDUE, sedangkan jadwal 18 bulan masih UPCOMING
        MvcResult vaccinesResult = mockMvc.perform(get("/api/v1/immunizations/child/" + childId)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode schedules = objectMapper.readTree(vaccinesResult.getResponse().getContentAsString()).path("data");
        String hb0ScheduleId = schedules.get(0).path("id").asString();
        assertThat(schedules.get(0).path("status").asString()).isEqualTo("OVERDUE");
        assertThat(schedules.get(17).path("status").asString()).isEqualTo("UPCOMING");

        // Penyelesaian jadwal vaksin oleh pemilik anak mengubah status menjadi COMPLETED secara persisten
        mockMvc.perform(patch("/api/v1/immunizations/" + hb0ScheduleId + "/complete")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "administeredDate": "%s",
                                  "clinicName": "RSIA Bunda",
                                  "batchNumber": "HB0-2026-A",
                                  "notes": "Kondisi bayi sehat"
                                }
                                """.formatted(dob)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(hb0ScheduleId))
                .andExpect(jsonPath("$.data.status").value("COMPLETED"))
                .andExpect(jsonPath("$.data.administeredDate").value(dob.toString()))
                .andExpect(jsonPath("$.data.clinicName").value("RSIA Bunda"))
                .andExpect(jsonPath("$.data.batchNumber").value("HB0-2026-A"));

        mockMvc.perform(get("/api/v1/immunizations/child/" + childId)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(hb0ScheduleId))
                .andExpect(jsonPath("$.data[0].status").value("COMPLETED"));
    }

    @Test
    @DisplayName("Isolasi kepemilikan: daftar anak hanya berbasis subjek JWT, dan akses/mutasi silang akun pada Child, Growth, & Immunization selalu mengembalikan 404 seragam tanpa membocorkan UUID")
    void crossUserAccessAndMutationAreIsolatedAndUniformlyRejectedWith404WithoutUuidLeakage() throws Exception {
        JsonNode userASession = registerUser("parent-a-" + UUID.randomUUID() + "@example.com", "Ibu Ani");
        String tokenA = userASession.path("accessToken").asString();
        String userAId = userASession.path("userId").asString();

        JsonNode userBSession = registerUser("parent-b-" + UUID.randomUUID() + "@example.com", "Ibu Bela");
        String tokenB = userBSession.path("accessToken").asString();
        String userBId = userBSession.path("userId").asString();

        LocalDate dobA = LocalDate.now().minusMonths(4);

        // User A mengirim field userId milik User B pada payload POST /api/v1/children -> harus diabaikan dan tetap memakai subjek JWT User A
        MvcResult childAResult = mockMvc.perform(post("/api/v1/children")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": "%s",
                                  "name": "Anak Ibu Ani",
                                  "gender": "GIRL",
                                  "dateOfBirth": "%s"
                                }
                                """.formatted(userBId, dobA)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.userId").value(userAId))
                .andReturn();

        String childAId = objectMapper.readTree(childAResult.getResponse().getContentAsString())
                .path("data").path("id").asString();

        MvcResult childBResult = mockMvc.perform(post("/api/v1/children")
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": "%s",
                                  "name": "Anak Ibu Bela",
                                  "gender": "BOY",
                                  "dateOfBirth": "%s"
                                }
                                """.formatted(userAId, dobA)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.userId").value(userBId))
                .andReturn();

        String childBId = objectMapper.readTree(childBResult.getResponse().getContentAsString())
                .path("data").path("id").asString();

        // GET /api/v1/children hanya mengembalikan anak milik subjek JWT meskipun diberi query param userId orang lain
        mockMvc.perform(get("/api/v1/children")
                        .param("userId", userBId)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(childAId))
                .andExpect(jsonPath("$.data[0].userId").value(userAId));

        mockMvc.perform(get("/api/v1/children")
                        .param("userId", userAId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(childBId))
                .andExpect(jsonPath("$.data[0].userId").value(userBId));

        MvcResult userAVaccines = mockMvc.perform(get("/api/v1/immunizations/child/" + childAId)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andReturn();

        String scheduleAId = objectMapper.readTree(userAVaccines.getResponse().getContentAsString())
                .path("data").get(0).path("id").asString();

        UUID nonExistentId = UUID.randomUUID();

        // 1. POST /api/v1/growth pada childId milik User A oleh User B -> 404 identik dengan childId tidak ada
        MvcResult crossUserRecordGrowth = mockMvc.perform(post("/api/v1/growth")
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "childId": "%s",
                                  "measurementDate": "%s",
                                  "weightKg": 6.40,
                                  "heightCm": 62.00
                                }
                                """.formatted(childAId, LocalDate.now())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Data anak tidak ditemukan"))
                .andReturn();

        MvcResult missingRecordGrowth = mockMvc.perform(post("/api/v1/growth")
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "childId": "%s",
                                  "measurementDate": "%s",
                                  "weightKg": 6.40,
                                  "heightCm": 62.00
                                }
                                """.formatted(nonExistentId, LocalDate.now())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andReturn();

        assertUniform404WithoutUuidLeakage(crossUserRecordGrowth, missingRecordGrowth, childAId, userAId, scheduleAId);

        // Pastikan tidak ada data pertumbuhan yang tersimpan pada anak User A
        mockMvc.perform(get("/api/v1/growth/child/" + childAId)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(0));

        // 2. GET /api/v1/growth/child/{childId} milik User A oleh User B -> 404 identik dengan childId tidak ada
        MvcResult crossUserGrowthHistory = mockMvc.perform(get("/api/v1/growth/child/" + childAId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Data anak tidak ditemukan"))
                .andReturn();

        MvcResult missingGrowthHistory = mockMvc.perform(get("/api/v1/growth/child/" + nonExistentId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andReturn();

        assertUniform404WithoutUuidLeakage(crossUserGrowthHistory, missingGrowthHistory, childAId, userAId, scheduleAId);

        // 3. GET /api/v1/immunizations/child/{childId} milik User A oleh User B -> 404 identik dengan childId tidak ada
        MvcResult crossUserVaccines = mockMvc.perform(get("/api/v1/immunizations/child/" + childAId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Data anak tidak ditemukan"))
                .andReturn();

        MvcResult missingVaccines = mockMvc.perform(get("/api/v1/immunizations/child/" + nonExistentId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andReturn();

        assertUniform404WithoutUuidLeakage(crossUserVaccines, missingVaccines, childAId, userAId, scheduleAId);

        // 4. PATCH /api/v1/immunizations/{scheduleId}/complete milik User A oleh User B -> 404 identik dengan scheduleId tidak ada
        String completePayload = """
                {
                  "administeredDate": "%s",
                  "clinicName": "Klinik Penyusup",
                  "batchNumber": "FAKE-99"
                }
                """.formatted(dobA);

        MvcResult crossUserCompleteVaccine = mockMvc.perform(patch("/api/v1/immunizations/" + scheduleAId + "/complete")
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(completePayload))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Jadwal vaksin tidak ditemukan"))
                .andReturn();

        MvcResult missingCompleteVaccine = mockMvc.perform(patch("/api/v1/immunizations/" + nonExistentId + "/complete")
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(completePayload))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andReturn();

        assertUniform404WithoutUuidLeakage(crossUserCompleteVaccine, missingCompleteVaccine, childAId, userAId, scheduleAId);

        // Pastikan jadwal vaksin milik anak User A sama sekali tidak berubah menjadi COMPLETED
        mockMvc.perform(get("/api/v1/immunizations/child/" + childAId)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(scheduleAId))
                .andExpect(jsonPath("$.data[0].status").value("OVERDUE"))
                .andExpect(jsonPath("$.data[0].clinicName").isEmpty());
    }

    private void assertUniform404WithoutUuidLeakage(
            MvcResult crossUserResult,
            MvcResult nonExistentResult,
            String victimChildId,
            String victimUserId,
            String victimScheduleId
    ) throws Exception {
        String crossBody = crossUserResult.getResponse().getContentAsString();
        String missingBody = nonExistentResult.getResponse().getContentAsString();

        assertThat(crossBody)
                .doesNotContain(victimChildId)
                .doesNotContain(victimUserId)
                .doesNotContain(victimScheduleId);

        String crossMessage = objectMapper.readTree(crossBody).path("message").asString();
        String missingMessage = objectMapper.readTree(missingBody).path("message").asString();
        assertThat(crossMessage).isNotBlank().isEqualTo(missingMessage);
    }

    @Nested
    @SpringBootTest
    @AutoConfigureMockMvc
    @ActiveProfiles("test")
    @Import(SchedulePersistenceFaultTestConfig.class)
    class TransactionalChildRegistrationRollbackIntegrationTest {

        @Autowired
        private MockMvc txMockMvc;

        @Autowired
        private ObjectMapper txObjectMapper;

        @Autowired
        private FaultInjectingChildVaccineRepository faultInjectingVaccineRepository;

        @AfterEach
        void disarmFault() {
            faultInjectingVaccineRepository.disarm();
        }

        @Test
        @DisplayName("Kegagalan penyimpanan jadwal vaksin di tengah pendaftaran anak membatalkan transaksi secara utuh tanpa meninggalkan profil anak yatim")
        void midSchedulePersistenceFailureRollsBackChildCreationAtomically() throws Exception {
            String registerBody = """
                    {
                      "email": "tx-rollback-%s@example.com",
                      "password": "Password123!",
                      "fullName": "Ibu Dinda"
                    }
                    """.formatted(UUID.randomUUID());

            MvcResult registerResult = txMockMvc.perform(post("/api/v1/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(registerBody))
                    .andExpect(status().isCreated())
                    .andReturn();

            String accessToken = txObjectMapper.readTree(registerResult.getResponse().getContentAsString())
                    .path("data").path("accessToken").asString();

            String childPayload = """
                    {
                      "name": "Arjuna",
                      "gender": "BOY",
                      "dateOfBirth": "%s"
                    }
                    """.formatted(LocalDate.now().minusMonths(1));

            faultInjectingVaccineRepository.armMidBatchFailure();

            MvcResult failedCreate = txMockMvc.perform(post("/api/v1/children")
                            .header("Authorization", "Bearer " + accessToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(childPayload))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.success").value(false))
                    .andReturn();

            assertThat(failedCreate.getResponse().getContentAsString())
                    .doesNotContain("SIMULATED_VACCINE_BATCH_DB_FAILURE_777");

            // Tidak boleh ada profil anak tanpa jadwal vaksin yang tertinggal di database
            txMockMvc.perform(get("/api/v1/children")
                            .header("Authorization", "Bearer " + accessToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.length()").value(0));

            // Pengguna non-VIP dapat mengulang pendaftaran anak pertama secara utuh beserta 18 jadwal vaksin
            MvcResult retryCreate = txMockMvc.perform(post("/api/v1/children")
                            .header("Authorization", "Bearer " + accessToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(childPayload))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andReturn();

            String childId = txObjectMapper.readTree(retryCreate.getResponse().getContentAsString())
                    .path("data").path("id").asString();

            txMockMvc.perform(get("/api/v1/immunizations/child/" + childId)
                            .header("Authorization", "Bearer " + accessToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.length()").value(18));
        }
    }

    @TestConfiguration
    static class SchedulePersistenceFaultTestConfig {

        @Bean
        @Primary
        public FaultInjectingChildVaccineRepository faultInjectingChildVaccineRepository(
                ChildVaccineRepositoryImpl delegate
        ) {
            return new FaultInjectingChildVaccineRepository(delegate);
        }
    }

    static class FaultInjectingChildVaccineRepository implements ChildVaccineRepository {

        private final ChildVaccineRepositoryImpl delegate;
        private final AtomicBoolean failNextSaveAll = new AtomicBoolean(false);

        FaultInjectingChildVaccineRepository(ChildVaccineRepositoryImpl delegate) {
            this.delegate = delegate;
        }

        void armMidBatchFailure() {
            failNextSaveAll.set(true);
        }

        void disarm() {
            failNextSaveAll.set(false);
        }

        @Override
        public ChildVaccineSchedule save(ChildVaccineSchedule schedule) {
            return delegate.save(schedule);
        }

        @Override
        public List<ChildVaccineSchedule> saveAll(List<ChildVaccineSchedule> schedules) {
            if (failNextSaveAll.compareAndSet(true, false)) {
                if (!schedules.isEmpty()) {
                    delegate.save(schedules.get(0));
                }
                throw new RuntimeException("SIMULATED_VACCINE_BATCH_DB_FAILURE_777");
            }
            return delegate.saveAll(schedules);
        }

        @Override
        public Optional<ChildVaccineSchedule> findById(UUID id) {
            return delegate.findById(id);
        }

        @Override
        public List<ChildVaccineSchedule> findByChildIdOrderByDueDateAsc(UUID childId) {
            return delegate.findByChildIdOrderByDueDateAsc(childId);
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
}
