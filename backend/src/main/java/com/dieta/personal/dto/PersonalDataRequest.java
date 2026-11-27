package com.dieta.personal.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.dieta.authentication.entity.PersonalData.ActivityIntensity;
import com.dieta.authentication.entity.PersonalData.CalculationSex;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

public record PersonalDataRequest(
        @Size(max = 50) String gender,
        CalculationSex calculationSex,
        @DecimalMin(value = "0", inclusive = false) @Digits(integer = 3, fraction = 2) BigDecimal weightKg,
        @DecimalMin(value = "0", inclusive = false) @Digits(integer = 3, fraction = 2) BigDecimal heightCm,
        @PastOrPresent LocalDate birthDate,
        @DecimalMin("0") @DecimalMax("100") @Digits(integer = 3, fraction = 2) BigDecimal bodyFatPercentage,
        Boolean practicesActivity,
        ActivityIntensity activityIntensity,
        @Size(max = 50) String energyFormula) {
}
