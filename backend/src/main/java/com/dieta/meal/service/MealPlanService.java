package com.dieta.meal.service;

import java.util.List;
import java.util.UUID;

import com.dieta.authentication.entity.User;
import com.dieta.meal.dto.MealPlanRecord;
import com.dieta.meal.dto.MealPlanRequest;
import com.dieta.meal.entity.MealPlan;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class MealPlanService {
    @Inject
    EntityManager entityManager;

    @Transactional
    public List<MealPlanRecord> list(UUID userId) {
        return entityManager.createQuery(
                        "SELECT plan FROM MealPlan plan WHERE plan.user.id = :userId AND plan.deletedAt IS NULL ORDER BY plan.updatedAt DESC",
                        MealPlan.class)
                .setParameter("userId", userId)
                .getResultList().stream().map(this::toRecord).toList();
    }

    public MealPlanRecord find(UUID userId, UUID planId) {
        return entityManager.createQuery(
                        "SELECT plan FROM MealPlan plan WHERE plan.id = :planId AND plan.user.id = :userId AND plan.deletedAt IS NULL",
                        MealPlan.class)
                .setParameter("planId", planId)
                .setParameter("userId", userId)
                .setMaxResults(1)
                .getResultList().stream().findFirst()
                .map(this::toRecord)
                .orElse(null);
    }

    @Transactional
    public MealPlanRecord save(UUID userId, MealPlanRequest request) {
        User user = entityManager.find(User.class, userId);
        if (user == null || user.deletedAt != null) {
            return null;
        }
        if (request.validFrom() != null && request.validUntil() != null
                && request.validUntil().isBefore(request.validFrom())) {
            throw new IllegalArgumentException("Invalid validity period");
        }

        MealPlan plan = new MealPlan();
        plan.user = user;
        apply(plan, request);
        entityManager.persist(plan);
        entityManager.flush();
        return toRecord(plan);
    }

    @Transactional
    public MealPlanRecord update(UUID userId, UUID planId, MealPlanRequest request) {
        MealPlan plan = entityManager.createQuery(
                        "SELECT plan FROM MealPlan plan WHERE plan.id = :planId AND plan.user.id = :userId AND plan.deletedAt IS NULL",
                        MealPlan.class)
                .setParameter("planId", planId)
                .setParameter("userId", userId)
                .setMaxResults(1)
                .getResultList().stream().findFirst()
                .orElse(null);
        if (plan == null) {
            return null;
        }
        if (request.validFrom() != null && request.validUntil() != null
                && request.validUntil().isBefore(request.validFrom())) {
            throw new IllegalArgumentException("Invalid validity period");
        }
        apply(plan, request);
        entityManager.flush();
        return toRecord(plan);
    }

    @Transactional
    public boolean delete(UUID userId, UUID planId) {
        MealPlan plan = entityManager.createQuery(
                        "SELECT plan FROM MealPlan plan WHERE plan.id = :planId AND plan.user.id = :userId AND plan.deletedAt IS NULL",
                        MealPlan.class)
                .setParameter("planId", planId)
                .setParameter("userId", userId)
                .setMaxResults(1)
                .getResultList().stream().findFirst()
                .orElse(null);
        if (plan == null) {
            return false;
        }
        plan.deletedAt = java.time.OffsetDateTime.now(java.time.ZoneOffset.UTC);
        plan.active = false;
        entityManager.flush();
        return true;
    }

    private void apply(MealPlan plan, MealPlanRequest request) {
        plan.name = request.name();
        plan.description = request.description();
        plan.active = request.active() == null ? true : request.active();
        plan.validFrom = request.validFrom();
        plan.validUntil = request.validUntil();
    }

    private MealPlanRecord toRecord(MealPlan plan) {
        return new MealPlanRecord(plan.id, plan.name, plan.description, plan.active,
                plan.validFrom, plan.validUntil, plan.createdAt, plan.updatedAt);
    }
}
