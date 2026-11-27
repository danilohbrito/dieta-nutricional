package com.dieta.meal.service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;

public final class MealConsumptionPolicy {
    private MealConsumptionPolicy() {
    }

    public static boolean canRectify(LocalDate consumptionDate, OffsetDateTime now, ZoneId zoneId) {
        LocalDate nowLocalDate = now.atZoneSameInstant(zoneId).toLocalDate();
        LocalDate finalRectificationDate = consumptionDate.plusDays(7);
        return !nowLocalDate.isAfter(finalRectificationDate);
    }

    public static boolean isPastConsumptionDay(LocalDate consumptionDate, OffsetDateTime now, ZoneId zoneId) {
        LocalDate nowLocalDate = now.atZoneSameInstant(zoneId).toLocalDate();
        return nowLocalDate.isAfter(consumptionDate);
    }

    public static OffsetDateTime dayEnd(LocalDate consumptionDate, ZoneId zoneId) {
        return consumptionDate.plusDays(1).atStartOfDay(zoneId).minusNanos(1)
                .toInstant().atOffset(java.time.ZoneOffset.UTC);
    }
}
