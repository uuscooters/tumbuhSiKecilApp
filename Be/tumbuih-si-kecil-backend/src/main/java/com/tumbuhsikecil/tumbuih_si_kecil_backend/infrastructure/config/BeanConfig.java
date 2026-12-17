package com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.config;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.RecordGrowthCommand;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.port.PasswordEncoderPort;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.port.TokenServicePort;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase.*;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.ChildRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.ChildVaccineRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.GrowthRecordRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.UserRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.service.ImmunizationScheduleGenerator;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.service.WhoGrowthCalculator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    public RegisterUserUseCase registerUserUseCase(
            UserRepository userRepository,
            PasswordEncoderPort passwordEncoder,
            TokenServicePort tokenService
    ) {
        return new RegisterUserUseCase(userRepository, passwordEncoder, tokenService);
    }

    @Bean
    public LoginUserUseCase loginUserUseCase(
            UserRepository userRepository,
            PasswordEncoderPort passwordEncoder,
            TokenServicePort tokenService
    ) {
        return new LoginUserUseCase(userRepository, passwordEncoder, tokenService);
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
