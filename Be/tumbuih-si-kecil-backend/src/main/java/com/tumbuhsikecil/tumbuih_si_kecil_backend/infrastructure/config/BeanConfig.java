package com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.config;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.port.PasswordEncoderPort;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.port.RefreshTokenPort;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.port.TokenServicePort;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase.*;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.ChildRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.ChildVaccineRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.GrowthRecordRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.RefreshTokenRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.UserRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.service.ImmunizationScheduleGenerator;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.service.WhoGrowthCalculator;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.time.Clock;

@Configuration
public class BeanConfig {

    @Bean
    @ConditionalOnMissingBean(Clock.class)
    public Clock systemClock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    @ConditionalOnMissingBean(RestClient.Builder.class)
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    public RegisterUserUseCase registerUserUseCase(
            UserRepository userRepository,
            PasswordEncoderPort passwordEncoder,
            TokenServicePort tokenService,
            RefreshTokenPort refreshTokenPort
    ) {
        return new RegisterUserUseCase(userRepository, passwordEncoder, tokenService, refreshTokenPort);
    }

    @Bean
    public LoginUserUseCase loginUserUseCase(
            UserRepository userRepository,
            PasswordEncoderPort passwordEncoder,
            TokenServicePort tokenService,
            RefreshTokenPort refreshTokenPort
    ) {
        return new LoginUserUseCase(userRepository, passwordEncoder, tokenService, refreshTokenPort);
    }

    @Bean
    public RefreshAccessTokenUseCase refreshAccessTokenUseCase(
            RefreshTokenRepository refreshTokenRepository,
            UserRepository userRepository,
            TokenServicePort tokenService,
            RefreshTokenPort refreshTokenPort,
            Clock clock
    ) {
        return new RefreshAccessTokenUseCase(
                refreshTokenRepository,
                userRepository,
                tokenService,
                refreshTokenPort,
                clock
        );
    }

    @Bean
    public LogoutUserUseCase logoutUserUseCase(
            RefreshTokenRepository refreshTokenRepository,
            RefreshTokenPort refreshTokenPort
    ) {
        return new LogoutUserUseCase(refreshTokenRepository, refreshTokenPort);
    }

    @Bean
    public RegisterChildUseCase getRegisterChildUseCase(
            ChildRepository childRepository,
            UserRepository  userRepository,
            ChildVaccineRepository childVaccineRepository,
            ImmunizationScheduleGenerator immunizationScheduleGenerator
    ) {
        return new RegisterChildUseCase(childRepository, userRepository, childVaccineRepository,immunizationScheduleGenerator);
    }

    @Bean
    public GetChildrenByUseCase getGetChildrenByUseCase(ChildRepository childRepository) {
        return new GetChildrenByUseCase(childRepository);
    }

    @Bean
    public WhoGrowthCalculator whoGrowthCalculator() {
        return new WhoGrowthCalculator();
    }

    @Bean
    public RecordGrowthUseCase recordGrowthUseCase(
            ChildRepository childRepository,
            GrowthRecordRepository growthRecordRepository,
            WhoGrowthCalculator whoGrowthCalculator
    ) {
        return new RecordGrowthUseCase(childRepository, growthRecordRepository, whoGrowthCalculator);
    }

    @Bean
    public GetChildGrowthHistoryUseCase getChildGrowthHistoryUseCase(ChildRepository childRepository, GrowthRecordRepository growthRecordRepository) {
        return new GetChildGrowthHistoryUseCase(growthRecordRepository, childRepository);
    }

    @Bean
    public ImmunizationScheduleGenerator immunizationScheduleGenerator() {
        return new ImmunizationScheduleGenerator();
    }

    @Bean
    public GetChildVaccinesUseCase getChildVaccinesUseCase(ChildRepository childRepository, ChildVaccineRepository childVaccineRepository) {
        return new GetChildVaccinesUseCase(childRepository, childVaccineRepository);
    }

    @Bean
    public CompleteVaccineUseCase completeVaccineUseCase(ChildRepository childRepository, ChildVaccineRepository childVaccineRepository) {
        return new CompleteVaccineUseCase(childRepository, childVaccineRepository);
    }

}
