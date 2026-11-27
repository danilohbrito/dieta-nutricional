package com.dieta.meal.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MealPlanRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 255) String description,
        Boolean active,
        LocalDate validFrom,
        LocalDate validUntil) {
}
