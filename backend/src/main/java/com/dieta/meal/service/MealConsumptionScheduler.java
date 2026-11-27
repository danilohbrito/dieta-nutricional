package com.dieta.meal.service;

import java.util.List;
import java.util.UUID;

import com.dieta.authentication.entity.User;

import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

@ApplicationScoped
public class MealConsumptionScheduler {
    @Inject
    EntityManager entityManager;

    @Inject
    MealConsumptionService mealConsumptionService;

    @Scheduled(every = "15m", concurrentExecution = Scheduled.ConcurrentExecution.SKIP)
    public void closePastPendingConsumptions() {
        List<UUID> userIds = entityManager.createQuery(
                        "SELECT user.id FROM User user WHERE user.deletedAt IS NULL",
                        UUID.class)
                .getResultList();
        for (UUID userId : userIds) {
            mealConsumptionService.closePastPendingForUser(userId);
        }
    }
}
