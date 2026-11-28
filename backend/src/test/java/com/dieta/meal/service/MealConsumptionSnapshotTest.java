package com.dieta.meal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.dieta.catalog.entity.FoodCatalogSnapshot;
import com.dieta.meal.entity.MealConsumptionItem;

class MealConsumptionSnapshotTest {
    @Test
    void copiesNutritionFromCatalogSnapshot() {
        FoodCatalogSnapshot snapshot = new FoodCatalogSnapshot();
        snapshot.energyKcal = new BigDecimal("123.50");
        snapshot.proteinG = new BigDecimal("2.50");
        snapshot.carbohydrateG = new BigDecimal("25.80");
        snapshot.fatG = new BigDecimal("1.00");
        snapshot.fiberG = new BigDecimal("3.20");
        snapshot.sodiumMg = new BigDecimal("4.10");

        MealConsumptionItem item = new MealConsumptionItem();
        MealConsumptionSnapshot.copyNutrition(item, snapshot);

        assertEquals(snapshot.energyKcal, item.energyKcalSnapshot);
        assertEquals(snapshot.proteinG, item.proteinGSnapshot);
        assertEquals(snapshot.carbohydrateG, item.carbohydrateGSnapshot);
        assertEquals(snapshot.fatG, item.fatGSnapshot);
        assertEquals(snapshot.fiberG, item.fiberGSnapshot);
        assertEquals(snapshot.sodiumMg, item.sodiumMGSnapshot);
    }

    @Test
    void keepsMissingNutritionMissing() {
        MealConsumptionItem item = new MealConsumptionItem();
        MealConsumptionSnapshot.copyNutrition(item, null);

        assertNull(item.energyKcalSnapshot);
        assertNull(item.proteinGSnapshot);
        assertNull(item.carbohydrateGSnapshot);
        assertNull(item.fatGSnapshot);
    }
}
