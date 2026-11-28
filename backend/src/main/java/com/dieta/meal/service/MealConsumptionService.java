package com.dieta.meal.service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import com.dieta.authentication.entity.User;
import com.dieta.catalog.entity.FoodCatalogSnapshot;
import com.dieta.meal.entity.MealConsumption;
import com.dieta.meal.entity.MealConsumptionItem;
import com.dieta.meal.entity.PlannedMeal;
import com.dieta.meal.entity.PlannedMealItem;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class MealConsumptionService {
    @Inject
    EntityManager entityManager;

    @Transactional
    public MealConsumption confirm(UUID userId, LocalDate consumptionDate,
            PlannedMeal.MealType mealType, String notes) {
        User user = entityManager.find(User.class, userId);
        if (user == null || user.deletedAt != null) {
            return null;
        }

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        ZoneId zoneId = ZoneId.of(user.timezone);
        MealConsumption consumption = entityManager.createQuery(
                        "SELECT consumption FROM MealConsumption consumption "
                                + "WHERE consumption.user.id = :userId AND consumption.consumptionDate = :date "
                                + "AND consumption.mealType = :mealType AND consumption.deletedAt IS NULL",
                        MealConsumption.class)
                .setParameter("userId", userId)
                .setParameter("date", consumptionDate)
                .setParameter("mealType", mealType)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .setMaxResults(1)
                .getResultList().stream().findFirst()
                .orElse(null);
        if (consumption == null) {
            consumption = new MealConsumption();
            consumption.user = user;
            consumption.consumptionDate = consumptionDate;
            consumption.mealType = mealType;
            consumption.status = MealConsumption.Status.PENDING;
        }

        if (!MealConsumptionPolicy.canRectify(consumptionDate, now, zoneId)
                || consumption.status == MealConsumption.Status.CANCELED) {
            throw new IllegalStateException("Consumption cannot be rectified");
        }

        consumption.status = MealConsumption.Status.CONFIRMED;
        consumption.confirmedAt = now;
        consumption.consumedAt = consumption.consumedAt == null ? now : consumption.consumedAt;
        consumption.notes = notes;
        if (consumption.id == null) {
            entityManager.persist(consumption);
        }
        entityManager.flush();
        snapshotPlannedItems(consumption, userId);
        entityManager.flush();
        return consumption;
    }

    @Transactional
    public int closePastPendingForUser(UUID userId) {
        User user = entityManager.find(User.class, userId);
        if (user == null || user.deletedAt != null) {
            return 0;
        }

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        LocalDate today = now.atZoneSameInstant(ZoneId.of(user.timezone)).toLocalDate();
        ZoneId zoneId = ZoneId.of(user.timezone);
        List<MealConsumption> pending = entityManager.createQuery(
                        "SELECT consumption FROM MealConsumption consumption WHERE consumption.user.id = :userId "
                                + "AND consumption.consumptionDate < :today AND consumption.status = :pending "
                                + "AND consumption.deletedAt IS NULL",
                        MealConsumption.class)
                .setParameter("userId", userId)
                .setParameter("today", today)
                .setParameter("pending", MealConsumption.Status.PENDING)
                .getResultList();
        for (MealConsumption consumption : pending) {
            consumption.status = MealConsumption.Status.CONFIRMED;
            consumption.confirmedAt = now;
            consumption.consumedAt = MealConsumptionPolicy.dayEnd(consumption.consumptionDate, zoneId);
            snapshotPlannedItems(consumption, userId);
        }
        entityManager.flush();
        return pending.size();
    }

    private void snapshotPlannedItems(MealConsumption consumption, UUID userId) {
        Long existingCount = entityManager.createQuery(
                        "SELECT COUNT(item) FROM MealConsumptionItem item WHERE item.consumption.id = :consumptionId",
                        Long.class)
                .setParameter("consumptionId", consumption.id)
                .getSingleResult();
        if (existingCount != null && existingCount > 0) {
            return;
        }

        PlannedMeal plannedMeal = entityManager.createQuery(
                        "SELECT meal FROM PlannedMeal meal "
                                + "WHERE meal.mealPlan.user.id = :userId "
                                + "AND meal.mealPlan.deletedAt IS NULL "
                                + "AND meal.mealPlan.active = true "
                                + "AND meal.mealType = :mealType "
                                + "AND (meal.mealPlan.validFrom IS NULL OR meal.mealPlan.validFrom <= :date) "
                                + "AND (meal.mealPlan.validUntil IS NULL OR meal.mealPlan.validUntil >= :date) "
                                + "ORDER BY meal.mealPlan.updatedAt DESC, meal.position",
                        PlannedMeal.class)
                .setParameter("userId", userId)
                .setParameter("mealType", consumption.mealType)
                .setParameter("date", consumption.consumptionDate)
                .setMaxResults(1)
                .getResultList().stream().findFirst()
                .orElse(null);

        if (plannedMeal == null) {
            return;
        }

        consumption.plannedMeal = plannedMeal;

        List<PlannedMealItem> plannedItems = entityManager.createQuery(
                        "SELECT item FROM PlannedMealItem item WHERE item.plannedMeal.id = :mealId "
                                + "ORDER BY item.position",
                        PlannedMealItem.class)
                .setParameter("mealId", plannedMeal.id)
                .getResultList();

        for (PlannedMealItem plannedItem : plannedItems) {
            FoodCatalogSnapshot latestSnapshot = entityManager.createQuery(
                            "SELECT snapshot FROM FoodCatalogSnapshot snapshot "
                                    + "WHERE snapshot.catalogItem.id = :catalogItemId "
                                    + "ORDER BY snapshot.effectiveAt DESC",
                            FoodCatalogSnapshot.class)
                    .setParameter("catalogItemId", plannedItem.catalogItem.id)
                    .setMaxResults(1)
                    .getResultList().stream().findFirst()
                    .orElse(null);

            MealConsumptionItem item = new MealConsumptionItem();
            item.consumption = consumption;
            item.catalogItem = plannedItem.catalogItem;
            item.snapshot = latestSnapshot;
            item.foodNameSnapshot = plannedItem.catalogItem.name;
            item.quantity = plannedItem.quantity;
            item.quantityUnit = plannedItem.quantityUnit;
            item.householdMeasure = plannedItem.householdMeasure;
            item.weightGSnapshot = plannedItem.catalogItem.weightG;
            MealConsumptionSnapshot.copyNutrition(item, latestSnapshot);
            entityManager.persist(item);
        }
    }
}
