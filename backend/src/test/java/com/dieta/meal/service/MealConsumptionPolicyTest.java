package com.dieta.meal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

class MealConsumptionPolicyTest {
    private final ZoneId zoneId = ZoneId.of("America/Sao_Paulo");
    private final LocalDate consumptionDate = LocalDate.of(2026, 11, 20);

    @Test
    void allowsRetificationThroughSeventhDay() {
        OffsetDateTime atSeventhDay = OffsetDateTime.of(2026, 11, 27, 23, 59, 59, 0, ZoneOffset.of("-03:00"));
        OffsetDateTime onEighthDay = OffsetDateTime.of(2026, 11, 28, 0, 0, 0, 0, ZoneOffset.of("-03:00"));

        assertTrue(MealConsumptionPolicy.canRectify(consumptionDate, atSeventhDay, zoneId));
        assertFalse(MealConsumptionPolicy.canRectify(consumptionDate, onEighthDay, zoneId));
    }

    @Test
    void detectsPastLocalConsumptionDay() {
        OffsetDateTime duringConsumptionDay = OffsetDateTime.of(2026, 11, 20, 12, 0, 0, 0, ZoneOffset.of("-03:00"));
        OffsetDateTime nextDay = OffsetDateTime.of(2026, 11, 21, 0, 0, 0, 0, ZoneOffset.of("-03:00"));

        assertFalse(MealConsumptionPolicy.isPastConsumptionDay(consumptionDate, duringConsumptionDay, zoneId));
        assertTrue(MealConsumptionPolicy.isPastConsumptionDay(consumptionDate, nextDay, zoneId));
    }

    @Test
    void convertsEndOfLocalConsumptionDayToUtc() {
        OffsetDateTime endUtc = MealConsumptionPolicy.dayEnd(consumptionDate, zoneId);

        assertEquals(OffsetDateTime.of(2026, 11, 21, 2, 59, 59, 999999999, java.time.ZoneOffset.UTC), endUtc);
    }
}
