package com.tumbuhsikecil.tumbuih_si_kecil_backend;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProdProfileConfigurationTest {

    private static Map<String, String> validProdArgs() {
        Map<String, String> args = new LinkedHashMap<>();
        args.put("DB_URL", "jdbc:h2:mem:prodsanitydb;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1");
        args.put("DB_USERNAME", "prod_user");
        args.put("DB_PASSWORD", "prod_strong_password_123");
        args.put("JWT_SECRET", "prod-jwt-secret-key-with-at-least-32-random-bytes!");
        args.put("MIDTRANS_SERVER_KEY", "Mid-server-prod-key-xyz");
        args.put("spring.datasource.driver-class-name", "org.h2.Driver");
        return args;
    }

    static Stream<Arguments> invalidProdConfigurations() {
        return Stream.of(
                Arguments.of("DB_URL kosong", "DB_URL", ""),
                Arguments.of("DB_URL spasi", "DB_URL", "   "),
                Arguments.of("DB_USERNAME kosong", "DB_USERNAME", ""),
                Arguments.of("DB_PASSWORD kosong", "DB_PASSWORD", ""),
                Arguments.of("JWT_SECRET kosong", "JWT_SECRET", ""),
                Arguments.of("JWT_SECRET kurang dari 32 byte", "JWT_SECRET", "short-secret-16b"),
                Arguments.of("MIDTRANS_SERVER_KEY kosong", "MIDTRANS_SERVER_KEY", "")
        );
    }

    @ParameterizedTest(name = "Profil prod wajib fail-fast saat {0}")
    @MethodSource("invalidProdConfigurations")
    void prodProfileFailsFastWhenRequiredCredentialIsBlankOrInvalid(
            String scenario,
            String keyToOverride,
            String invalidValue
    ) {
        Map<String, String> props = validProdArgs();
        props.put(keyToOverride, invalidValue);

        assertThatThrownBy(() -> startProdContext(props))
                .as("Startup profil prod harus gagal cepat ketika %s", scenario)
                .isInstanceOf(RuntimeException.class)
                .hasStackTraceContaining(keyToOverride);
    }

    @Test
    @DisplayName("Profil prod wajib fail-fast ketika variabel lingkungan kredensial tidak disuplai sama sekali")
    void prodProfileFailsFastWhenRequiredEnvVarsAreUnset() {
        assertThatThrownBy(() -> startProdContext(Map.of()))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("Profil prod menonaktifkan show-sql & H2 console serta menjalankan ddl-auto=validate di atas Flyway")
    void prodProfileEnforcesStrictValidationAndDisablesDebugFeatures() {
        try (ConfigurableApplicationContext context = startProdContext(validProdArgs())) {
            ConfigurableEnvironment env = context.getEnvironment();
            assertThat(env.getActiveProfiles()).containsExactly("prod");
            assertThat(env.getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("validate");
            assertThat(env.getProperty("spring.jpa.show-sql")).isEqualTo("false");
            assertThat(env.getProperty("spring.h2.console.enabled")).isEqualTo("false");
            assertThat(env.getProperty("server.error.include-stacktrace")).isEqualTo("never");
            assertThat(env.getProperty("server.error.include-message")).isEqualTo("never");
            assertThat(env.getProperty("spring.flyway.enabled")).isEqualTo("true");
        }
    }

    private ConfigurableApplicationContext startProdContext(Map<String, String> properties) {
        List<String> cliArgs = new ArrayList<>();
        cliArgs.add("--spring.profiles.active=prod");
        properties.forEach((k, v) -> cliArgs.add("--" + k + "=" + v));

        return new SpringApplicationBuilder(TumbuihSiKecilBackendApplication.class)
                .web(WebApplicationType.NONE)
                .run(cliArgs.toArray(String[]::new));
    }
}
