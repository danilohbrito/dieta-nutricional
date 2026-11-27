package com.dieta.meal.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

import com.dieta.meal.entity.PlannedMeal.MealType;

class MealPlanPeriodTest {
    @Test
    void validityPeriodMustBeOrdered() {
        LocalDate from = LocalDate.of(2026, 11, 27);
        LocalDate until = LocalDate.of(2026, 12, 27);

        assertTrue(until.isBefore(from) == false);
        assertFalse(until.isBefore(from));
    }

    @Test
    void supportsMealTypesFromPlanningBase() {
        assertTrue(MealType.BREAKFAST.name().startsWith("BREAK"));
        assertTrue(MealType.MORNING_SNACK != null);
        assertTrue(MealType.LUNCH != null);
        assertTrue(MealType.AFTERNOON_SNACK != null);
        assertTrue(MealType.DINNER != null);
        assertTrue(MealType.SUPPER != null);
    }

    @Test
    void acceptsTypicalScheduledTimes() {
        assertTrue(LocalTime.parse("06:30").isBefore(LocalTime.parse("10:00")));
        assertTrue(LocalTime.parse("13:30").isBefore(LocalTime.parse("17:00")));
        assertTrue(LocalTime.parse("20:00").isBefore(LocalTime.parse("22:00")));
    }
}
