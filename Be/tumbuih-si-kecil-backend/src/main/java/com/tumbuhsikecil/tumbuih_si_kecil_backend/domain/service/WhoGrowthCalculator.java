package com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.service;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.Gender;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.NutritionStatus;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.ZScoreResult;

import java.util.Comparator;
import java.util.Map;

public class WhoGrowthCalculator {

    public record Lms(double l, double m, double s) {} // LMS (Lambda, Mu, Sigma)

    // Table WHO berat badan menurut Umur (Weight for Age) Balita 0 - 60 bulan
    private static final Map<Integer,Lms> WFA_BOYS = Map.ofEntries(
            Map.entry(0, new Lms(0.3487, 3.3464, 0.14602)),
            Map.entry(1, new Lms(0.2585, 4.4709, 0.13395)),
            Map.entry(2, new Lms(0.1907, 5.6148, 0.12353)),
            Map.entry(3, new Lms(0.1376, 6.4429, 0.11651)),
            Map.entry(4, new Lms(0.0945, 7.0465, 0.11181)),
            Map.entry(5, new Lms(0.0583, 7.5312, 0.10860)),
            Map.entry(6, new Lms(0.0270, 7.9348, 0.10639)),
            Map.entry(9, new Lms(-0.0483, 8.8785, 0.10324)),
            Map.entry(12, new Lms(-0.1061, 9.6450, 0.10250)),
            Map.entry(18, new Lms(-0.1873, 10.9490, 0.10334)),
            Map.entry(24, new Lms(-0.2413, 12.1517, 0.10543)), // 2 tahun
            Map.entry(36, new Lms(-0.3150, 14.3377, 0.11050)), // 3 tahun
            Map.entry(48, new Lms(-0.3620, 16.3268, 0.11650)), // 4 tahun
            Map.entry(60, new Lms(-0.3950, 18.3456, 0.12300))  // 5 tahun
    );

    private static final Map<Integer, Lms> WFA_GIRLS = Map.ofEntries(
            Map.entry(0, new Lms(0.3809, 3.2322, 0.14171)),
            Map.entry(1, new Lms(0.2858, 4.1873, 0.13459)),
            Map.entry(2, new Lms(0.2079, 5.1281, 0.12648)),
            Map.entry(3, new Lms(0.1427, 5.8458, 0.12028)),
            Map.entry(4, new Lms(0.0872, 6.4237, 0.11585)),
            Map.entry(5, new Lms(0.0392, 6.8992, 0.11269)),
            Map.entry(6, new Lms(-0.0028, 7.2970, 0.11046)),
            Map.entry(9, new Lms(-0.1034, 8.2201, 0.10719)),
            Map.entry(12, new Lms(-0.1782, 8.9627, 0.10647)),
            Map.entry(18, new Lms(-0.2798, 10.2404, 0.10777)),
            Map.entry(24, new Lms(-0.3470, 11.4795, 0.11100)), // 2 tahun
            Map.entry(36, new Lms(-0.4350, 13.8654, 0.11720)), // 3 tahun
            Map.entry(48, new Lms(-0.4910, 16.0742, 0.12450)), // 4 tahun
            Map.entry(60, new Lms(-0.5280, 18.2371, 0.13250))  // 5 tahun
    );
    // Tabel WHO Tinggi/Panjang Badan menurut Umur (Height-for-Age / Stunting) 0 - 60 Bulan
    private static final Map<Integer, Lms> HFA_BOYS = Map.ofEntries(
            Map.entry(0, new Lms(1.0, 49.8842, 0.03795)),
            Map.entry(3, new Lms(1.0, 61.4292, 0.03362)),
            Map.entry(6, new Lms(1.0, 67.6236, 0.03273)),
            Map.entry(12, new Lms(1.0, 75.7483, 0.03295)),
            Map.entry(24, new Lms(1.0, 87.1215, 0.03494)),
            Map.entry(36, new Lms(1.0, 96.1120, 0.03680)),
            Map.entry(48, new Lms(1.0, 103.324, 0.03850)),
            Map.entry(60, new Lms(1.0, 110.021, 0.04010))
    );
    private static final Map<Integer, Lms> HFA_GIRLS = Map.ofEntries(
            Map.entry(0, new Lms(1.0, 49.1446, 0.03790)),
            Map.entry(3, new Lms(1.0, 59.8029, 0.03390)),
            Map.entry(6, new Lms(1.0, 65.7311, 0.03308)),
            Map.entry(12, new Lms(1.0, 74.0186, 0.03343)),
            Map.entry(24, new Lms(1.0, 85.7000, 0.03540)),
            Map.entry(36, new Lms(1.0, 95.1230, 0.03750)),
            Map.entry(48, new Lms(1.0, 102.712, 0.03920)),
            Map.entry(60, new Lms(1.0, 109.432, 0.04100))
    );

    public ZScoreResult calculate(
            Gender gender,
            int ageInMonths,
            double weightKg,
            double heightCm
    ) {
        int boundedMonth = Math.max(0, Math.min(60, ageInMonths));

        Lms wfaLms = findClosestLms(gender == Gender.BOY ? WFA_BOYS : WFA_GIRLS, boundedMonth);
        Lms hfaLms = findClosestLms(gender == Gender.BOY ? HFA_BOYS : HFA_GIRLS, boundedMonth);

        double wfaZ = computeZ(weightKg, wfaLms);
        double hfaZ = computeZ(heightCm, hfaLms);

        NutritionStatus wfaStatus = evaluateWeightStatus(wfaZ);
        NutritionStatus hfaStatus = evaluateHeightStatus(hfaZ);

        return ZScoreResult.of(wfaZ, wfaStatus, hfaZ, hfaStatus);
    }

    private double computeZ(double y, Lms lms){
        if(Math.abs(lms.l()) < 0.001) {
            return Math.log(y / lms.m()) / lms.s();
        }

        return (Math.pow(y / lms.m(), lms.l()) - 1.0) / (lms.s() * lms.l());
    }

    private Lms findClosestLms(Map<Integer, Lms> map, int month) {
        if(map.containsKey(month)) return map.get(month);

        return map.entrySet().stream()
                .min((a,b) -> Integer.compare(Math.abs(a.getKey() - month), Math.abs(b.getKey() - month)))
                .map(Map.Entry::getValue)
                .orElse(new Lms(1.0, 10.0, 0.1));
    }

    private NutritionStatus evaluateWeightStatus(double z) {
        if (z < -3.0) return NutritionStatus.SEVERELY_WASTED;
        if (z < -2.0) return NutritionStatus.WASTED;
        if (z <= 1.0) return NutritionStatus.NORMAL;
        if (z <= 2.0) return NutritionStatus.RISK_OF_OVERWEIGHT;
        if (z <= 3.0) return NutritionStatus.OVERWEIGHT;
        return NutritionStatus.OBESE;
    }
    private NutritionStatus evaluateHeightStatus(double z) {
        if (z < -3.0) return NutritionStatus.SEVERELY_STUNTED;
        if (z < -2.0) return NutritionStatus.STUNTED;
        if (z <= 3.0) return NutritionStatus.NORMAL_HEIGHT;
        return NutritionStatus.TALL;
    }
}
