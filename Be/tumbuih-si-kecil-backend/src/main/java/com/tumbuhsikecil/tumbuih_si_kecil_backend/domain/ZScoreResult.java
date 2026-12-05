package com.tumbuhsikecil.tumbuih_si_kecil_backend.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record ZScoreResult(
        BigDecimal weightForAgeZScore,
        NutritionStatus weightForAgeStatus,
        BigDecimal heightForAgeZScore,
        NutritionStatus heightForAgeStatus
) {
    public static ZScoreResult of(double wfa, NutritionStatus wfaStatus, double hfa, NutritionStatus hfaStatus) {
        BigDecimal wfaRounded = BigDecimal.valueOf(wfa).setScale(2, RoundingMode.HALF_UP);
        BigDecimal hfaRounded = BigDecimal.valueOf(hfa).setScale(2, RoundingMode.HALF_UP);

        return new ZScoreResult(wfaRounded, wfaStatus, hfaRounded, hfaStatus);
    }
}
