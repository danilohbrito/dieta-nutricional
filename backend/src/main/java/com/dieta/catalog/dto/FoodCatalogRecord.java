package com.dieta.catalog.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record FoodCatalogRecord(
        UUID id,
        String sourceName,
        String sourceCode,
        String sourceVersion,
        String category,
        String name,
        BigDecimal weightG,
        String householdMeasure,
        boolean active) {
}
