package com.dieta.meal.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.dieta.meal.entity.PlannedMealItem.QuantityUnit;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PlannedMealItemRequest(
        @NotNull UUID catalogItemId,
        @NotNull @DecimalMin("0.01") BigDecimal quantity,
        @NotNull QuantityUnit quantityUnit,
        @Size(max = 255) String householdMeasure,
        @Min(1) Integer position) {
}
