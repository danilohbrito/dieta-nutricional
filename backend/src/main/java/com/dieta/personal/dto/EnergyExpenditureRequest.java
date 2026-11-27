package com.dieta.personal.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.dieta.authentication.entity.PersonalData.ActivityIntensity;
import com.dieta.authentication.entity.PersonalData.CalculationSex;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

public record EnergyExpenditureRequest(
        @NotNull LocalDate date,
        @DecimalMin(value = "0", inclusive = false) @Digits(integer = 3, fraction = 2) BigDecimal weightKg,
        @DecimalMin(value = "0", inclusive = false) @Digits(integer = 3, fraction = 2) BigDecimal heightCm,
        LocalDate birthDate,
        CalculationSex calculationSex,
        @NotNull Mode mode,
        ActivityIntensity activityIntensity,
        @DecimalMin("0") @Digits(integer = 9, fraction = 2) BigDecimal activityCalories) {
    public enum Mode {
        FACTOR, MANUAL
    }
}