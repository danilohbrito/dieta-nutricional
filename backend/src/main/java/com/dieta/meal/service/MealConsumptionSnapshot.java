package com.dieta.meal.service;

import com.dieta.catalog.entity.FoodCatalogSnapshot;
import com.dieta.meal.entity.MealConsumptionItem;

public final class MealConsumptionSnapshot {
    private MealConsumptionSnapshot() {
    }

    public static void copyNutrition(MealConsumptionItem item, FoodCatalogSnapshot snapshot) {
        if (snapshot == null) {
            item.energyKcalSnapshot = null;
            item.proteinGSnapshot = null;
            item.carbohydrateGSnapshot = null;
            item.fatGSnapshot = null;
            item.fiberGSnapshot = null;
            item.sodiumMGSnapshot = null;
            return;
        }

        item.energyKcalSnapshot = snapshot.energyKcal;
        item.proteinGSnapshot = snapshot.proteinG;
        item.carbohydrateGSnapshot = snapshot.carbohydrateG;
        item.fatGSnapshot = snapshot.fatG;
        item.fiberGSnapshot = snapshot.fiberG;
        item.sodiumMGSnapshot = snapshot.sodiumMg;
    }
}
