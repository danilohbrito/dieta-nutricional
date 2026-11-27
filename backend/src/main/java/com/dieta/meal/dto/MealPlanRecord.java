package com.dieta.meal.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record MealPlanRecord(
        UUID id,
        String name,
        String description,
        boolean active,
        LocalDate validFrom,
        LocalDate validUntil,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}
