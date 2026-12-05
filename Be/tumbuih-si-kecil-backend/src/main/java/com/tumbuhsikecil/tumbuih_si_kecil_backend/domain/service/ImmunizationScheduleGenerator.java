package com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.service;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.Child;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.ChildVaccineSchedule;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ImmunizationScheduleGenerator {

    private record VaccineTemplate(String name, int ageInMonths){}

    // Master jadwal Imunisasi IDAI 0 - 24 Bulan
    private static final List<VaccineTemplate> IDAI_VACCINES = List.of(
            new VaccineTemplate("Hepatitis B 0", 0),
            new VaccineTemplate("BCG", 1),
            new VaccineTemplate("Polio 1 (Tetes)", 1),
            new VaccineTemplate("DPT-HB-Hib 1", 2),
            new VaccineTemplate("Polio 2 (Tetes)", 2),
            new VaccineTemplate("PVC 1", 2),
            new VaccineTemplate("Rotavirus 1", 2),
            new VaccineTemplate("DPT-HB-Hib 2", 3),
            new VaccineTemplate("Polio 3 (Tetes)", 3),
            new VaccineTemplate("DPT-HB-Hib 3", 4),
            new VaccineTemplate("Polio 4 / IPV 1 (Suntik)", 4),
            new VaccineTemplate("Rotavirus 2", 4),
            new VaccineTemplate("PCV 2", 6),
            new VaccineTemplate("Influenza 1", 6),
            new VaccineTemplate("Campak / MR 1", 9),
            new VaccineTemplate("PVC 3 (Booster)", 12),
            new VaccineTemplate("DPT-HB-Hib (Booster)", 18),
            new VaccineTemplate("Campak / MR 2 (Booster)", 18)
    );

    public List<ChildVaccineSchedule> generateSchedule(Child child) {
        LocalDate dob = child.getDateOfBirth();
        List<ChildVaccineSchedule> schedules = new ArrayList<>();

        for (VaccineTemplate template : IDAI_VACCINES) {
            LocalDate dueDate = dob.plusMonths(template.ageInMonths());
            schedules.add(ChildVaccineSchedule.create(
                    child.getId(),
                    template.name,
                    template.ageInMonths(),
                    dueDate
            ));
        }
        return schedules;
    }
}
