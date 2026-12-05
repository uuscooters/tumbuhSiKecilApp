package com.tumbuhsikecil.tumbuih_si_kecil_backend.application.usecase;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.ChildResponse;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.dto.RegisterChildCommand;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.Child;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.ChildVaccineSchedule;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.User;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.ChildRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.ChildVaccineRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.UserRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.service.ImmunizationScheduleGenerator;

import java.util.List;

public class RegisterChildUseCase {
    private final ChildRepository childRepository;
    private final UserRepository userRepository;
    private final ChildVaccineRepository childVaccineRepository;
    private final ImmunizationScheduleGenerator immunizationScheduleGenerator;

    public RegisterChildUseCase(
            ChildRepository childRepository,
            UserRepository userRepository,
            ChildVaccineRepository childVaccineRepository,
            ImmunizationScheduleGenerator immunizationScheduleGenerator
    ) {
        this.childRepository = childRepository;
        this.userRepository = userRepository;
        this.childVaccineRepository = childVaccineRepository;
        this.immunizationScheduleGenerator = immunizationScheduleGenerator;
    }

    public ChildResponse execute(RegisterChildCommand command) {
        List<Child> existingChildren = childRepository.findByUserId(command.userId());
        User user = userRepository.findById(command.userId()).orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!user.isPremium() && existingChildren.size() >= 1) {
            throw new IllegalArgumentException("Anda belum berlangganan premium, Silahkan Upgrade ke Tumbuh si Kecil VIP!");
        }

        String name = command.name() != null ? command.name() : "";
        Child child = Child.create(
                command.userId(),
                name,
                command.gender(),
                command.dateOfBirth(),
                command.photoUrl()
        );
        Child saved = childRepository.save(child);

        // Otomatis generate jadwal vaksin IDAI untuk anak tersebut
        List<ChildVaccineSchedule> schedules = immunizationScheduleGenerator.generateSchedule(saved);
        childVaccineRepository.saveAll(schedules);

        return ChildResponse.fromDomain(saved);
    }
}
