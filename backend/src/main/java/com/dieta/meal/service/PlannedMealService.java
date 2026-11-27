package com.dieta.meal.service;

import java.util.List;
import java.util.UUID;

import com.dieta.catalog.entity.FoodCatalogItem;
import com.dieta.meal.dto.PlannedMealItemRecord;
import com.dieta.meal.dto.PlannedMealItemRequest;
import com.dieta.meal.dto.PlannedMealRecord;
import com.dieta.meal.dto.PlannedMealRequest;
import com.dieta.meal.entity.MealPlan;
import com.dieta.meal.entity.PlannedMeal;
import com.dieta.meal.entity.PlannedMealItem;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class PlannedMealService {
    @Inject
    EntityManager entityManager;

    @Transactional
    public PlannedMealRecord addMeal(UUID userId, UUID planId, PlannedMealRequest request) {
        MealPlan plan = ownedPlan(userId, planId);
        if (plan == null) {
            return null;
        }

        long conflictCount = entityManager.createQuery(
                        "SELECT COUNT(meal) FROM PlannedMeal meal WHERE meal.mealPlan.id = :planId "
                                + "AND (meal.mealType = :type OR meal.scheduledTime = :time)", Long.class)
                .setParameter("planId", planId)
                .setParameter("type", request.mealType())
                .setParameter("time", request.scheduledTime())
                .getSingleResult();
        if (conflictCount > 0) {
            throw new IllegalStateException("Meal type or scheduled time already exists");
        }

        PlannedMeal meal = new PlannedMeal();
        meal.mealPlan = plan;
        meal.mealType = request.mealType();
        meal.scheduledTime = request.scheduledTime();
        meal.position = request.position() == null ? 1 : request.position();
        entityManager.persist(meal);
        entityManager.flush();
        return toMealRecord(meal);
    }

    @Transactional
    public PlannedMealItemRecord addItem(UUID userId, UUID planId, UUID mealId,
            PlannedMealItemRequest request) {
        PlannedMeal meal = ownedMeal(userId, planId, mealId);
        if (meal == null) {
            return null;
        }

        FoodCatalogItem catalogItem = entityManager.find(FoodCatalogItem.class, request.catalogItemId());
        if (catalogItem == null || !catalogItem.active || catalogItem.deletedAt != null) {
            return null;
        }

        int position = request.position() == null ? 1 : request.position();
        long positionCount = entityManager.createQuery(
                        "SELECT COUNT(item) FROM PlannedMealItem item WHERE item.plannedMeal.id = :mealId AND item.position = :position",
                        Long.class)
                .setParameter("mealId", mealId)
                .setParameter("position", position)
                .getSingleResult();
        if (positionCount > 0) {
            throw new IllegalStateException("Meal item position already exists");
        }

        PlannedMealItem item = new PlannedMealItem();
        item.plannedMeal = meal;
        item.catalogItem = catalogItem;
        item.quantity = request.quantity();
        item.quantityUnit = request.quantityUnit();
        item.householdMeasure = request.householdMeasure() == null
                ? catalogItem.householdMeasure
                : request.householdMeasure();
        item.position = position;
        entityManager.persist(item);
        entityManager.flush();
        return toItemRecord(item);
    }

    @Transactional
    public PlannedMealRecord findMeal(UUID userId, UUID planId, UUID mealId) {
        PlannedMeal meal = ownedMeal(userId, planId, mealId);
        return meal == null ? null : toMealRecord(meal);
    }

    @Transactional
    public List<PlannedMealRecord> listMeals(UUID userId, UUID planId) {
        if (ownedPlan(userId, planId) == null) {
            return null;
        }
        return entityManager.createQuery(
                        "SELECT meal FROM PlannedMeal meal WHERE meal.mealPlan.id = :planId ORDER BY meal.scheduledTime, meal.position",
                        PlannedMeal.class)
                .setParameter("planId", planId)
                .getResultList().stream().map(this::toMealRecord).toList();
    }

    @Transactional
    public PlannedMealRecord updateMeal(UUID userId, UUID planId, UUID mealId,
            PlannedMealRequest request) {
        PlannedMeal meal = ownedMeal(userId, planId, mealId);
        if (meal == null) {
            return null;
        }

        long conflictCount = entityManager.createQuery(
                        "SELECT COUNT(existing) FROM PlannedMeal existing WHERE existing.mealPlan.id = :planId "
                                + "AND existing.id <> :mealId AND (existing.mealType = :type OR existing.scheduledTime = :time)",
                        Long.class)
                .setParameter("planId", planId)
                .setParameter("mealId", mealId)
                .setParameter("type", request.mealType())
                .setParameter("time", request.scheduledTime())
                .getSingleResult();
        if (conflictCount > 0) {
            throw new IllegalStateException("Meal type or scheduled time already exists");
        }

        meal.mealType = request.mealType();
        meal.scheduledTime = request.scheduledTime();
        meal.position = request.position() == null ? meal.position : request.position();
        entityManager.flush();
        return toMealRecord(meal);
    }

    @Transactional
    public boolean deleteMeal(UUID userId, UUID planId, UUID mealId) {
        PlannedMeal meal = ownedMeal(userId, planId, mealId);
        if (meal == null) {
            return false;
        }
        entityManager.remove(meal);
        entityManager.flush();
        normalizeMealPositions(planId);
        return true;
    }

    @Transactional
    public PlannedMealItemRecord updateItem(UUID userId, UUID planId, UUID mealId,
            UUID itemId, PlannedMealItemRequest request) {
        PlannedMeal meal = ownedMeal(userId, planId, mealId);
        if (meal == null) {
            return null;
        }

        PlannedMealItem item = entityManager.createQuery(
                        "SELECT item FROM PlannedMealItem item WHERE item.id = :itemId AND item.plannedMeal.id = :mealId",
                        PlannedMealItem.class)
                .setParameter("itemId", itemId)
                .setParameter("mealId", mealId)
                .setMaxResults(1)
                .getResultList().stream().findFirst()
                .orElse(null);
        if (item == null) {
            return null;
        }

        FoodCatalogItem catalogItem = entityManager.find(FoodCatalogItem.class, request.catalogItemId());
        if (catalogItem == null || !catalogItem.active || catalogItem.deletedAt != null) {
            return null;
        }

        int position = request.position() == null ? item.position : request.position();
        long conflictCount = entityManager.createQuery(
                        "SELECT COUNT(existing) FROM PlannedMealItem existing WHERE existing.plannedMeal.id = :mealId "
                                + "AND existing.id <> :itemId AND existing.position = :position",
                        Long.class)
                .setParameter("mealId", mealId)
                .setParameter("itemId", itemId)
                .setParameter("position", position)
                .getSingleResult();
        if (conflictCount > 0) {
            throw new IllegalStateException("Meal item position already exists");
        }

        item.catalogItem = catalogItem;
        item.quantity = request.quantity();
        item.quantityUnit = request.quantityUnit();
        item.householdMeasure = request.householdMeasure() == null
                ? catalogItem.householdMeasure
                : request.householdMeasure();
        item.position = position;
        entityManager.flush();
        return toItemRecord(item);
    }

    @Transactional
    public boolean deleteItem(UUID userId, UUID planId, UUID mealId, UUID itemId) {
        PlannedMeal meal = ownedMeal(userId, planId, mealId);
        if (meal == null) {
            return false;
        }
        PlannedMealItem item = entityManager.createQuery(
                        "SELECT item FROM PlannedMealItem item WHERE item.id = :itemId AND item.plannedMeal.id = :mealId",
                        PlannedMealItem.class)
                .setParameter("itemId", itemId)
                .setParameter("mealId", mealId)
                .setMaxResults(1)
                .getResultList().stream().findFirst()
                .orElse(null);
        if (item == null) {
            return false;
        }
        entityManager.remove(item);
        entityManager.flush();
        normalizeItemPositions(mealId);
        return true;
    }

    private MealPlan ownedPlan(UUID userId, UUID planId) {
        return entityManager.createQuery(
                        "SELECT plan FROM MealPlan plan WHERE plan.id = :planId AND plan.user.id = :userId AND plan.deletedAt IS NULL",
                        MealPlan.class)
                .setParameter("planId", planId)
                .setParameter("userId", userId)
                .setMaxResults(1)
                .getResultList().stream().findFirst()
                .orElse(null);
    }

    private PlannedMeal ownedMeal(UUID userId, UUID planId, UUID mealId) {
        return entityManager.createQuery(
                        "SELECT meal FROM PlannedMeal meal WHERE meal.id = :mealId AND meal.mealPlan.id = :planId "
                                + "AND meal.mealPlan.user.id = :userId",
                        PlannedMeal.class)
                .setParameter("mealId", mealId)
                .setParameter("planId", planId)
                .setParameter("userId", userId)
                .setMaxResults(1)
                .getResultList().stream().findFirst()
                .orElse(null);
    }

    private PlannedMealRecord toMealRecord(PlannedMeal meal) {
        List<PlannedMealItemRecord> items = entityManager.createQuery(
                        "SELECT item FROM PlannedMealItem item WHERE item.plannedMeal.id = :mealId ORDER BY item.position",
                        PlannedMealItem.class)
                .setParameter("mealId", meal.id)
                .getResultList().stream().map(this::toItemRecord).toList();
        return new PlannedMealRecord(meal.id, meal.mealType, meal.scheduledTime, meal.position,
                items, meal.createdAt, meal.updatedAt);
    }

    private PlannedMealItemRecord toItemRecord(PlannedMealItem item) {
        return new PlannedMealItemRecord(item.id, item.catalogItem.id, item.catalogItem.name,
                item.quantity, item.quantityUnit, item.householdMeasure, item.position);
    }

    private void normalizeMealPositions(UUID planId) {
        List<PlannedMeal> meals = entityManager.createQuery(
                        "SELECT meal FROM PlannedMeal meal WHERE meal.mealPlan.id = :planId ORDER BY meal.scheduledTime, meal.position",
                        PlannedMeal.class)
                .setParameter("planId", planId)
                .getResultList();
        int position = 1;
        for (PlannedMeal meal : meals) {
            meal.position = position++;
        }
        entityManager.flush();
    }

    private void normalizeItemPositions(UUID mealId) {
        List<PlannedMealItem> items = entityManager.createQuery(
                        "SELECT item FROM PlannedMealItem item WHERE item.plannedMeal.id = :mealId ORDER BY item.position",
                        PlannedMealItem.class)
                .setParameter("mealId", mealId)
                .getResultList();
        int position = 1;
        for (PlannedMealItem item : items) {
            item.position = position++;
        }
        entityManager.flush();
    }
}
