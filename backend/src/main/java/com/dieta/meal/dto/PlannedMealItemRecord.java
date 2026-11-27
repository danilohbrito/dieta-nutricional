package com.dieta.meal.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.dieta.meal.entity.PlannedMealItem.QuantityUnit;

public record PlannedMealItemRecord(
        UUID id,
        UUID catalogItemId,
        String catalogItemName,
        BigDecimal quantity,
        QuantityUnit quantityUnit,
        String householdMeasure,
        int position) {
}
