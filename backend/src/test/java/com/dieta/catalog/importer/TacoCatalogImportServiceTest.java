package com.dieta.catalog.importer;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.dieta.catalog.dto.TacoFoodRow;
import com.dieta.catalog.entity.FoodCatalogSnapshot;

class TacoCatalogImportServiceTest {
    @Test
    void detectsEqualAndChangedNutritionSnapshots() {
        TacoCatalogImportService service = new TacoCatalogImportService();

        TacoFoodRow row = new TacoFoodRow(
                "1", "Cereais", "Arroz", new BigDecimal("100.00"),
                new BigDecimal("123.534"), new BigDecimal("2.588"),
                new BigDecimal("25.809"), new BigDecimal("1.000"));

        FoodCatalogSnapshot snapshot = new FoodCatalogSnapshot();
        snapshot.energyKcal = new BigDecimal("123.534");
        snapshot.proteinG = new BigDecimal("2.588");
        snapshot.carbohydrateG = new BigDecimal("25.809");
        snapshot.fatG = new BigDecimal("1.000");

        assertTrue(service.sameNutrition(snapshot, row));

        snapshot.energyKcal = new BigDecimal("124.000");
        assertFalse(service.sameNutrition(snapshot, row));
    }
}
