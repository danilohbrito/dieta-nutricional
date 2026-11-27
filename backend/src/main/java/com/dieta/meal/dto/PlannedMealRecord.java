package com.dieta.meal.dto;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import com.dieta.meal.entity.PlannedMeal.MealType;

public record PlannedMealRecord(
        UUID id,
        MealType mealType,
        LocalTime scheduledTime,
        int position,
        List<PlannedMealItemRecord> items,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}
