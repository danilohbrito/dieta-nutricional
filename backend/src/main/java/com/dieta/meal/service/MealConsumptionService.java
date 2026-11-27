package com.dieta.meal.service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.UUID;

import com.dieta.authentication.entity.User;
import com.dieta.meal.entity.MealConsumption;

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
            com.dieta.meal.entity.PlannedMeal.MealType mealType, String notes) {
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
        java.util.List<MealConsumption> pending = entityManager.createQuery(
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
        }
        entityManager.flush();
        return pending.size();
    }
}
