package com.dieta.meal.dto;

import java.time.LocalTime;

import com.dieta.meal.entity.PlannedMeal.MealType;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PlannedMealRequest(
        @NotNull MealType mealType,
        @NotNull LocalTime scheduledTime,
        @Min(1) Integer position) {
}
