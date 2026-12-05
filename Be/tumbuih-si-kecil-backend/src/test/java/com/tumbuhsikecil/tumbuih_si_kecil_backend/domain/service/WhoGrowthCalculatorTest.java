package com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.service;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.Gender;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.NutritionStatus;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.ZScoreResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WhoGrowthCalculatorTest {

    private WhoGrowthCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new WhoGrowthCalculator();
    }

    @Test
    @DisplayName("Anak laki-laki 0 bulan tepat di medianharus berstatus normal & Z-Score ~0")
    void testBoyNewbornMedian() {
        ZScoreResult result = calculator.calculate(Gender.BOY, 0, 3.3464, 49.8842);

        assertEquals(NutritionStatus.NORMAL, result.weightForAgeStatus());
        assertEquals(NutritionStatus.NORMAL_HEIGHT, result.heightForAgeStatus());
        assertEquals(0.0, result.weightForAgeZScore().doubleValue(), 0.05);
        assertEquals(0.0, result.heightForAgeZScore().doubleValue(), 0.05);
    }

    @Test
    @DisplayName("Balita Perempuan 60 Bulan (5 Tahun) di median harus berstatus NORMAL")
    void testGirlFiveYearsMedian() {
        ZScoreResult result = calculator.calculate(Gender.GIRL, 60, 18.2371, 109.432);

        assertEquals(NutritionStatus.NORMAL, result.weightForAgeStatus());
        assertEquals(NutritionStatus.NORMAL_HEIGHT, result.heightForAgeStatus());
        assertEquals(0.0, result.weightForAgeZScore().doubleValue(), 0.05);
    }

    @Test
    @DisplayName("Anak dengan berat & tinggi sangat rendah harus terdeteksi SEVERELY_WASTED & SEVERELY_STUNTED")
    void testSeverelyMastedAndStunted() {
        ZScoreResult result = calculator.calculate(Gender.BOY, 12, 6.0, 65.0);

        assertEquals(NutritionStatus.SEVERELY_WASTED, result.weightForAgeStatus());
        assertEquals(NutritionStatus.SEVERELY_STUNTED, result.heightForAgeStatus());
        assertTrue(result.weightForAgeZScore().doubleValue() < -3.0);
        assertTrue(result.heightForAgeZScore().doubleValue() < -3.0);
    }

    @Test
    @DisplayName("Usia di luar rentang 0-60 bulan tetap aman di-clamp tanpa error")
    void testAgeClamping() {
        ZScoreResult result = calculator.calculate(Gender.BOY, 75, 18.3456, 110.021);

        assertNotNull(result);
        assertEquals(NutritionStatus.NORMAL, result.weightForAgeStatus());
    }
}