package com.dieta.catalog.dto;

import java.math.BigDecimal;

/**
 * Representa uma linha da aba principal da planilha TACO.
 * Cada alimento gera uma instancia deste DTO.
 */
public record TacoFoodRow(
        String sourceCode,
        String category,
        String name,
        BigDecimal weightG,
        BigDecimal energyKcal,
        BigDecimal proteinG,
        BigDecimal carbohydrateG,
        BigDecimal fatG) {
}
