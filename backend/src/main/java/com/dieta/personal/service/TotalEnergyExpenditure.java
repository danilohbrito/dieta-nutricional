package com.dieta.personal.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

import com.dieta.authentication.entity.PersonalData.ActivityIntensity;

public final class TotalEnergyExpenditure {
    private TotalEnergyExpenditure() {
    }

    public static BigDecimal factorFor(ActivityIntensity activityIntensity) {
        if (activityIntensity == null) {
            return BigDecimal.ONE;
        }
        return switch (activityIntensity) {
            case SEDENTARY -> new BigDecimal("1.2");
            case LIGHT -> new BigDecimal("1.375");
            case MODERATE -> new BigDecimal("1.55");
            case ACTIVE -> new BigDecimal("1.725");
            case VERY_ACTIVE -> new BigDecimal("1.9");
        };
    }

    public static Optional<BigDecimal> withActivityFactor(BigDecimal basalCalories,
            ActivityIntensity activityIntensity) {
        if (basalCalories == null) {
            return Optional.empty();
        }
        requireNonNegative(basalCalories);
        return Optional.of(basalCalories.multiply(factorFor(activityIntensity)).setScale(2, RoundingMode.HALF_UP));
    }

    public static Optional<BigDecimal> withManualActivity(BigDecimal basalCalories, BigDecimal activityCalories) {
        if (basalCalories == null || activityCalories == null) {
            return Optional.empty();
        }
        requireNonNegative(basalCalories);
        requireNonNegative(activityCalories);
        return Optional.of(basalCalories.add(activityCalories).setScale(2, RoundingMode.HALF_UP));
    }

    private static void requireNonNegative(BigDecimal calories) {
        if (calories.signum() < 0) {
            throw new IllegalArgumentException("Calories must not be negative");
        }
    }
}