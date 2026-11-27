package com.dieta.personal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.dieta.authentication.entity.PersonalData.CalculationSex;

class MifflinStJeorTest {
    private final BigDecimal weight = new BigDecimal("70");
    private final BigDecimal height = new BigDecimal("175");
    private final LocalDate birthDate = LocalDate.of(1996, 11, 27);
    private final LocalDate referenceDate = LocalDate.of(2026, 11, 27);

    @Test
    void calculatesBasalMetabolismForBothParameters() {
        assertEquals(new BigDecimal("1648.75"),
                MifflinStJeor.calculate(weight, height, birthDate, CalculationSex.MALE, referenceDate).orElseThrow());
        assertEquals(new BigDecimal("1482.75"),
                MifflinStJeor.calculate(weight, height, birthDate, CalculationSex.FEMALE, referenceDate).orElseThrow());
    }

    @Test
    void usesCompletedAgeBeforeBirthday() {
        assertEquals(new BigDecimal("1653.75"),
                MifflinStJeor.calculate(weight, height, birthDate, CalculationSex.MALE,
                        referenceDate.minusDays(1)).orElseThrow());
    }

    @Test
    void leavesResultAbsentWhenRequiredDataIsMissing() {
        assertTrue(MifflinStJeor.calculate(null, height, birthDate, CalculationSex.MALE, referenceDate).isEmpty());
        assertTrue(MifflinStJeor.calculate(weight, null, birthDate, CalculationSex.MALE, referenceDate).isEmpty());
        assertTrue(MifflinStJeor.calculate(weight, height, null, CalculationSex.MALE, referenceDate).isEmpty());
        assertTrue(MifflinStJeor.calculate(weight, height, birthDate, null, referenceDate).isEmpty());
    }

    @Test
    void rejectsInvalidMeasurementsAndFutureBirthDate() {
        assertThrows(IllegalArgumentException.class,
                () -> MifflinStJeor.calculate(BigDecimal.ZERO, height, birthDate, CalculationSex.MALE, referenceDate));
        assertThrows(IllegalArgumentException.class,
                () -> MifflinStJeor.calculate(weight, BigDecimal.ZERO, birthDate, CalculationSex.MALE, referenceDate));
        assertThrows(IllegalArgumentException.class,
                () -> MifflinStJeor.calculate(weight, height, referenceDate.plusDays(1), CalculationSex.MALE, referenceDate));
        assertThrows(NullPointerException.class,
                () -> MifflinStJeor.calculate(weight, height, birthDate, CalculationSex.MALE, null));
    }
}