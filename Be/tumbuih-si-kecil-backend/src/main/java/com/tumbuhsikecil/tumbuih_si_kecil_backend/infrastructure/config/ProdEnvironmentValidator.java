package com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.config;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
@Profile("prod")
public class ProdEnvironmentValidator implements BeanFactoryPostProcessor, EnvironmentAware {

    private static final List<RequiredProperty> REQUIRED_PROPERTIES = List.of(
            new RequiredProperty("spring.datasource.url", "DB_URL"),
            new RequiredProperty("spring.datasource.username", "DB_USERNAME"),
            new RequiredProperty("spring.datasource.password", "DB_PASSWORD"),
            new RequiredProperty("jwt.secret", "JWT_SECRET"),
            new RequiredProperty("midtrans.server-key", "MIDTRANS_SERVER_KEY")
    );

    private Environment environment;

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        for (RequiredProperty prop : REQUIRED_PROPERTIES) {
            String value;
            try {
                value = environment.getProperty(prop.key());
            } catch (RuntimeException ex) {
                throw new IllegalStateException(
                        "Konfigurasi wajib profil prod belum diset: " + prop.envName(), ex);
            }
            if (value == null || value.isBlank()) {
                throw new IllegalStateException(
                        "Konfigurasi wajib profil prod tidak boleh kosong: " + prop.envName());
            }
        }

        String jwtSecret = environment.getProperty("jwt.secret");
        if (jwtSecret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "Konfigurasi wajib profil prod tidak valid: JWT_SECRET minimal 32 byte.");
        }
    }

    private record RequiredProperty(String key, String envName) {
    }
}
