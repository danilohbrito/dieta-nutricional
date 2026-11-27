package com.dieta.personal.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

public final class BodyMassIndex {
    private static final BigDecimal SQUARE_CENTIMETERS_PER_SQUARE_METER = BigDecimal.valueOf(10_000);

    private BodyMassIndex() {
    }

    public static Optional<BigDecimal> calculate(BigDecimal weightKg, BigDecimal heightCm) {
        if (weightKg == null || heightCm == null) {
            return Optional.empty();
        }
        if (weightKg.signum() <= 0 || heightCm.signum() <= 0) {
            throw new IllegalArgumentException("Weight and height must be positive");
        }

        BigDecimal value = weightKg.multiply(SQUARE_CENTIMETERS_PER_SQUARE_METER)
                .divide(heightCm.multiply(heightCm), 2, RoundingMode.HALF_UP);
        return Optional.of(value);
    }
}