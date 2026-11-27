package com.dieta.personal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class BodyMassIndexTest {
    @Test
    void calculatesAndRoundsIndex() {
        assertEquals(new BigDecimal("22.86"),
                BodyMassIndex.calculate(new BigDecimal("70"), new BigDecimal("175")).orElseThrow());
        assertEquals(new BigDecimal("24.69"),
                BodyMassIndex.calculate(new BigDecimal("80"), new BigDecimal("180")).orElseThrow());
    }

    @Test
    void leavesResultAbsentWhenDataIsMissing() {
        assertTrue(BodyMassIndex.calculate(null, new BigDecimal("175")).isEmpty());
        assertTrue(BodyMassIndex.calculate(new BigDecimal("70"), null).isEmpty());
        assertTrue(BodyMassIndex.calculate(null, null).isEmpty());
    }

    @Test
    void rejectsNonPositiveMeasurements() {
        assertThrows(IllegalArgumentException.class,
                () -> BodyMassIndex.calculate(BigDecimal.ZERO, new BigDecimal("175")));
        assertThrows(IllegalArgumentException.class,
                () -> BodyMassIndex.calculate(new BigDecimal("70"), BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> BodyMassIndex.calculate(new BigDecimal("-1"), new BigDecimal("175")));
        assertThrows(IllegalArgumentException.class,
                () -> BodyMassIndex.calculate(new BigDecimal("70"), new BigDecimal("-1")));
    }
}