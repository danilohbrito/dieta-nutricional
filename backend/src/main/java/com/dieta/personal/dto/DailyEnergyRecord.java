package com.dieta.personal.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

import com.dieta.authentication.entity.PersonalData.ActivityIntensity;
import com.dieta.authentication.entity.PersonalData.CalculationSex;
import com.dieta.personal.dto.EnergyExpenditureRequest.Mode;

public record DailyEnergyRecord(
        LocalDate date,
        BigDecimal weightKg,
        BigDecimal heightCm,
        LocalDate birthDate,
        CalculationSex calculationSex,
        Mode mode,
        ActivityIntensity activityIntensity,
        BigDecimal activityFactor,
        BigDecimal activityCalories,
        BigDecimal basalCalories,
        BigDecimal totalCalories,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}