package com.dieta.personal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.dieta.authentication.entity.PersonalData.ActivityIntensity;
import com.dieta.authentication.entity.PersonalData.CalculationSex;
import com.dieta.personal.dto.EnergyExpenditureRequest;
import com.dieta.personal.dto.PersonalDataRecord;

class DailyEnergyPersonalDataTest {
    @Test
    void usesPersonalDataOnlyWhenRequestIsMissingValues() {
        PersonalDataRecord personal = new PersonalDataRecord(
                UUID.randomUUID(), null, CalculationSex.FEMALE,
                new BigDecimal("65.00"), new BigDecimal("170.00"),
                LocalDate.of(1995, 5, 10), null, true,
                ActivityIntensity.MODERATE, null,
                OffsetDateTime.now(), OffsetDateTime.now());

        EnergyExpenditureRequest request = new EnergyExpenditureRequest(
                LocalDate.of(2026, 11, 27), null, new BigDecimal("175.00"), null,
                null, EnergyExpenditureRequest.Mode.FACTOR, null, null);

        EnergyExpenditureRequest resolved = DailyEnergyCalculator.applyPersonalData(request, personal);

        assertEquals(new BigDecimal("65.00"), resolved.weightKg());
        assertEquals(new BigDecimal("175.00"), resolved.heightCm());
        assertEquals(LocalDate.of(1995, 5, 10), resolved.birthDate());
        assertEquals(CalculationSex.FEMALE, resolved.calculationSex());
        assertEquals(ActivityIntensity.MODERATE, resolved.activityIntensity());
    }

    @Test
    void manualModeDoesNotLoadProfileIntensity() {
        PersonalDataRecord personal = new PersonalDataRecord(
                UUID.randomUUID(), null, CalculationSex.MALE,
                new BigDecimal("70.00"), new BigDecimal("175.00"),
                LocalDate.of(1996, 11, 27), null, true,
                ActivityIntensity.ACTIVE, null,
                OffsetDateTime.now(), OffsetDateTime.now());

        EnergyExpenditureRequest request = new EnergyExpenditureRequest(
                LocalDate.of(2026, 11, 27), null, null, null,
                null, EnergyExpenditureRequest.Mode.MANUAL, null,
                new BigDecimal("250.00"));

        EnergyExpenditureRequest resolved = DailyEnergyCalculator.applyPersonalData(request, personal);

        assertNull(resolved.activityIntensity());
        assertEquals(new BigDecimal("250.00"), resolved.activityCalories());
    }
}
