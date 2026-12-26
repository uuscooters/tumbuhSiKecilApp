package com.tumbuhsikecil.tumbuih_si_kecil_backend;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class InfrastructureHealthAndSchemaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    @DisplayName("Setiap custom security OncePerRequestFilter wajib menonaktifkan auto-registrasi servlet ganda")
    @SuppressWarnings("rawtypes")
    void customSecurityFiltersDisableDuplicateServletContainerRegistration() {
        Map<String, OncePerRequestFilter> filters = applicationContext.getBeansOfType(OncePerRequestFilter.class);
        Collection<FilterRegistrationBean> registrations =
                applicationContext.getBeansOfType(FilterRegistrationBean.class).values();

        List<OncePerRequestFilter> customSecurityFilters = filters.values().stream()
                .filter(f -> f.getClass().getPackageName()
                        .startsWith("com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.security"))
                .toList();

        assertThat(customSecurityFilters).isNotEmpty();

        for (OncePerRequestFilter securityFilter : customSecurityFilters) {
            boolean disabledRegistrationPresent = registrations.stream()
                    .anyMatch(reg -> reg.getFilter() == securityFilter && !reg.isEnabled());
            assertThat(disabledRegistrationPresent)
                    .as("Filter %s must have a FilterRegistrationBean with setEnabled(false)",
                            securityFilter.getClass().getSimpleName())
                    .isTrue();
        }
    }

    @Test
    @DisplayName("GET /actuator/health dapat diakses secara publik dan mengembalikan 200 UP tanpa detail komponen internal")
    void publicHealthEndpointReturnsUpWithoutInternalDetails() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components").doesNotExist())
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @Test
    @DisplayName("Seluruh endpoint actuator lain (/actuator, /actuator/env, /actuator/beans, /actuator/info, /actuator/flyway, /actuator/metrics) tertutup dan nonaktif")
    void otherActuatorEndpointsRemainDisabledAndUnexposed() throws Exception {
        List<String> nonHealthActuatorPaths = List.of(
                "/actuator",
                "/actuator/env",
                "/actuator/beans",
                "/actuator/info",
                "/actuator/flyway",
                "/actuator/metrics"
        );

        for (String path : nonHealthActuatorPaths) {
            int unauthStatus = mockMvc.perform(get(path))
                    .andReturn()
                    .getResponse()
                    .getStatus();
            assertThat(unauthStatus)
                    .as("Unauthenticated access to %s must not succeed", path)
                    .isIn(401, 403, 404);
        }

        String accessToken = registerAndExtractToken("operator-" + UUID.randomUUID() + "@example.com");

        for (String path : nonHealthActuatorPaths) {
            mockMvc.perform(get(path).header("Authorization", "Bearer " + accessToken))
                    .andExpect(status().isNotFound());
        }
    }

    @Test
    @DisplayName("Skema Flyway V1 tervalidasi mendukung alur HTTP end-to-end user, anak, 18 jadwal vaksin IDAI, dan pertumbuhan WHO")
    void flywayValidatedSchemaSupportsEndToEndHttpPersistenceAcrossDomainTables() throws Exception {
        String accessToken = registerAndExtractToken("parent-" + UUID.randomUUID() + "@example.com");
        LocalDate dob = LocalDate.now().minusMonths(2);

        String childBody = """
                {
                  "name": "Alya Putri",
                  "gender": "GIRL",
                  "dateOfBirth": "%s",
                  "photoUrl": null
                }
                """.formatted(dob);

        MvcResult childResult = mockMvc.perform(post("/api/v1/children")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(childBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Alya Putri"))
                .andReturn();

        String childId = objectMapper.readTree(childResult.getResponse().getContentAsString())
                .path("data").path("id").asString();

        MvcResult vaccinesResult = mockMvc.perform(get("/api/v1/immunizations/child/" + childId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode vaccines = objectMapper.readTree(vaccinesResult.getResponse().getContentAsString()).path("data");
        assertThat(vaccines.isArray()).isTrue();
        assertThat(vaccines.size()).isEqualTo(18);

        String firstScheduleId = vaccines.get(0).path("id").asString();
        String completeVaccineBody = """
                {
                  "administeredDate": "%s",
                  "clinicName": "Puskesmas Kecamatan",
                  "batchNumber": "BATCH-01",
                  "notes": "Kondisi sehat"
                }
                """.formatted(LocalDate.now().minusDays(1));

        mockMvc.perform(patch("/api/v1/immunizations/" + firstScheduleId + "/complete")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(completeVaccineBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"));

        String growthBody = """
                {
                  "childId": "%s",
                  "measurementDate": "%s",
                  "weightKg": 5.20,
                  "heightCm": 57.50,
                  "headCircumferenceCm": 38.40,
                  "notes": "Penimbangan Posyandu"
                }
                """.formatted(childId, LocalDate.now());

        mockMvc.perform(post("/api/v1/growth")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(growthBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.childId").value(childId));

        mockMvc.perform(get("/api/v1/growth/child/" + childId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1));
    }

    private String registerAndExtractToken(String email) throws Exception {
        String body = """
                {
                  "email": "%s",
                  "password": "Password123!",
                  "fullName": "Operator Test"
                }
                """.formatted(email);

        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode data = objectMapper.readTree(result.getResponse().getContentAsString()).path("data");
        String token = data.path("accessToken").asString("");
        return token.isEmpty() ? data.path("token").asString("") : token;
    }
}
