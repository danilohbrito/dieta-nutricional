package com.dieta.personal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.hibernate.validator.HibernateValidator;
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.Test;

import com.dieta.authentication.entity.PersonalData.ActivityIntensity;
import com.dieta.authentication.entity.PersonalData.CalculationSex;
import com.dieta.personal.dto.EnergyExpenditureRequest;
import com.dieta.personal.dto.EnergyExpenditureRequest.Mode;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class TotalEnergyExpenditureTest {
    private final BigDecimal basal = new BigDecimal("1600.00");

    @Test
    void calculatesAllFiveActivityLevels() {
        assertEquals(new BigDecimal("1920.00"), TotalEnergyExpenditure.withActivityFactor(basal, ActivityIntensity.SEDENTARY).orElseThrow());
        assertEquals(new BigDecimal("2200.00"), TotalEnergyExpenditure.withActivityFactor(basal, ActivityIntensity.LIGHT).orElseThrow());
        assertEquals(new BigDecimal("2480.00"), TotalEnergyExpenditure.withActivityFactor(basal, ActivityIntensity.MODERATE).orElseThrow());
        assertEquals(new BigDecimal("2760.00"), TotalEnergyExpenditure.withActivityFactor(basal, ActivityIntensity.ACTIVE).orElseThrow());
        assertEquals(new BigDecimal("3040.00"), TotalEnergyExpenditure.withActivityFactor(basal, ActivityIntensity.VERY_ACTIVE).orElseThrow());
    }

    @Test
    void usesFactorOneWithoutSelectedLevel() {
        assertEquals(basal, TotalEnergyExpenditure.withActivityFactor(basal, null).orElseThrow());
    }

    @Test
    void addsOnlyTheManualActivityCalories() {
        assertEquals(new BigDecimal("1850.50"),
                TotalEnergyExpenditure.withManualActivity(basal, new BigDecimal("250.50")).orElseThrow());
        assertEquals(basal, TotalEnergyExpenditure.withManualActivity(basal, BigDecimal.ZERO).orElseThrow());
    }

    @Test
    void doesNotAssumeMissingCaloriesAreZero() {
        assertTrue(TotalEnergyExpenditure.withActivityFactor(null, ActivityIntensity.LIGHT).isEmpty());
        assertTrue(TotalEnergyExpenditure.withManualActivity(null, new BigDecimal("250")).isEmpty());
        assertTrue(TotalEnergyExpenditure.withManualActivity(basal, null).isEmpty());
    }

    @Test
    void rejectsNegativeCalories() {
        assertThrows(IllegalArgumentException.class,
                () -> TotalEnergyExpenditure.withActivityFactor(new BigDecimal("-1"), null));
        assertThrows(IllegalArgumentException.class,
                () -> TotalEnergyExpenditure.withManualActivity(basal, new BigDecimal("-1")));
    }

    @Test
    void providesOneDescribedOptionForEachActivityLevel() {
        var options = ActivityLevelOptions.all();

        assertEquals(ActivityIntensity.values().length, options.size());
        for (ActivityIntensity intensity : ActivityIntensity.values()) {
            var matches = options.stream().filter(option -> option.code() == intensity).toList();
            assertEquals(1, matches.size());
            assertEquals(TotalEnergyExpenditure.factorFor(intensity), matches.getFirst().factor());
            assertTrue(!matches.getFirst().label().isBlank());
            assertTrue(!matches.getFirst().description().isBlank());
        }
    }

    @Test
    void calculatesDailyBasalPlusManualActivity() {
        var request = new EnergyExpenditureRequest(LocalDate.of(2026, 11, 27),
                new BigDecimal("70"), new BigDecimal("175"), LocalDate.of(1996, 11, 27),
                CalculationSex.MALE, Mode.MANUAL, null, new BigDecimal("250"));

        var result = DailyEnergyCalculator.calculate(request);
        assertEquals(new BigDecimal("1648.75"), result.basalCalories());
        assertEquals(new BigDecimal("1898.75"), result.totalCalories());
    }

    @Test
    void calculatesDailyBasalTimesFactorOrDefault() {
        var request = new EnergyExpenditureRequest(LocalDate.of(2026, 11, 27),
                new BigDecimal("70"), new BigDecimal("175"), LocalDate.of(1996, 11, 27),
                CalculationSex.MALE, Mode.FACTOR, null, null);

        assertEquals(new BigDecimal("1648.75"), DailyEnergyCalculator.calculate(request).totalCalories());
    }

    @Test
    void leavesDailyTotalAbsentWhenManualCaloriesAreMissing() {
        var request = new EnergyExpenditureRequest(LocalDate.of(2026, 11, 27),
                new BigDecimal("70"), new BigDecimal("175"), LocalDate.of(1996, 11, 27),
                CalculationSex.MALE, Mode.MANUAL, null, null);

        assertEquals(null, DailyEnergyCalculator.calculate(request).totalCalories());
    }

    @Test
    void rejectsMixingCalculationModes() {
        var request = new EnergyExpenditureRequest(LocalDate.of(2026, 11, 27),
                new BigDecimal("70"), new BigDecimal("175"), LocalDate.of(1996, 11, 27),
                CalculationSex.MALE, Mode.MANUAL, ActivityIntensity.LIGHT, new BigDecimal("250"));

        assertThrows(IllegalArgumentException.class, () -> DailyEnergyCalculator.calculate(request));
    }

    @Test
    void validatesDatabasePrecisionAndManualCalories() {
        try (ValidatorFactory factory = Validation.byProvider(HibernateValidator.class)
                .configure()
                .messageInterpolator(new ParameterMessageInterpolator())
                .buildValidatorFactory()) {
            Validator validator = factory.getValidator();
            LocalDate date = LocalDate.of(2026, 11, 27);
            EnergyExpenditureRequest valid = new EnergyExpenditureRequest(date, new BigDecimal("70.50"),
                    new BigDecimal("175.25"), null, null, Mode.MANUAL, null, BigDecimal.ZERO);
            EnergyExpenditureRequest excessivePrecision = new EnergyExpenditureRequest(date, new BigDecimal("70.123"),
                    new BigDecimal("175"), null, null, Mode.MANUAL, null, BigDecimal.ZERO);
            EnergyExpenditureRequest negativeCalories = new EnergyExpenditureRequest(date, null, null, null,
                    null, Mode.MANUAL, null, new BigDecimal("-1"));

            assertTrue(validator.validate(valid).isEmpty());
            assertFalse(validator.validate(excessivePrecision).isEmpty());
            assertFalse(validator.validate(negativeCalories).isEmpty());
        }
    }
}