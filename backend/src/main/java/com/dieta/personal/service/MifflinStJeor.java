package com.dieta.personal.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;
import java.util.Optional;

import com.dieta.authentication.entity.PersonalData.CalculationSex;

public final class MifflinStJeor {
    private MifflinStJeor() {
    }

    public static Optional<BigDecimal> calculate(BigDecimal weightKg, BigDecimal heightCm,
            LocalDate birthDate, CalculationSex calculationSex, LocalDate referenceDate) {
        Objects.requireNonNull(referenceDate, "Reference date is required");
        if (weightKg == null || heightCm == null || birthDate == null || calculationSex == null) {
            return Optional.empty();
        }
        if (weightKg.signum() <= 0 || heightCm.signum() <= 0 || birthDate.isAfter(referenceDate)) {
            throw new IllegalArgumentException("Invalid measurements or birth date");
        }

        int age = Period.between(birthDate, referenceDate).getYears();
        int adjustment = switch (calculationSex) {
            case MALE -> 5;
            case FEMALE -> -161;
        };
        BigDecimal value = weightKg.multiply(BigDecimal.TEN)
                .add(heightCm.multiply(new BigDecimal("6.25")))
                .subtract(BigDecimal.valueOf(age).multiply(BigDecimal.valueOf(5)))
                .add(BigDecimal.valueOf(adjustment));
        return Optional.of(value.setScale(2, RoundingMode.HALF_UP));
    }
}