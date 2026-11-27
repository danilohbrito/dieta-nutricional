package com.dieta.meal.dto;

import java.time.LocalDate;

import com.dieta.meal.entity.PlannedMeal.MealType;

import jakarta.validation.constraints.NotNull;

public record MealConsumptionConfirmationRequest(
        @NotNull LocalDate consumptionDate,
        @NotNull MealType mealType,
        String notes) {
}
