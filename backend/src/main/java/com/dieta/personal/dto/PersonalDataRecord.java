package com.dieta.personal.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import com.dieta.authentication.entity.PersonalData.ActivityIntensity;
import com.dieta.authentication.entity.PersonalData.CalculationSex;

public record PersonalDataRecord(
        UUID id,
        String gender,
        CalculationSex calculationSex,
        BigDecimal weightKg,
        BigDecimal heightCm,
        LocalDate birthDate,
        BigDecimal bodyFatPercentage,
        Boolean practicesActivity,
        ActivityIntensity activityIntensity,
        String energyFormula,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}
