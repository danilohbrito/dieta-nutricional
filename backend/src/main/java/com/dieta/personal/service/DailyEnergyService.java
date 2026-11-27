package com.dieta.personal.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.hibernate.query.NativeQuery;

import com.dieta.personal.dto.DailyEnergyRecord;
import com.dieta.personal.dto.EnergyExpenditureRequest;
import com.dieta.personal.dto.EnergyExpenditureRequest.Mode;
import com.dieta.personal.dto.EnergyExpenditureResponse;
import com.dieta.personal.entity.DailyEnergyExpenditure;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class DailyEnergyService {
    @Inject
    EntityManager entityManager;

    @Transactional
    public DailyEnergyRecord save(UUID userId, EnergyExpenditureRequest request) {
        EnergyExpenditureResponse calculation = DailyEnergyCalculator.calculate(request);
        NativeQuery<?> query = entityManager.createNativeQuery(
                        "INSERT INTO daily_energy_expenditure "
                                + "(id, user_id, expenditure_date, weight_kg, height_cm, birth_date, calculation_sex, "
                                + "calculation_mode, activity_intensity, activity_factor, activity_calories, basal_calories, total_calories) "
                                + "VALUES (:id, :userId, :date, :weight, :height, :birthDate, CAST(:sex AS varchar), "
                                + ":mode, CAST(:intensity AS varchar), :factor, :activityCalories, :basal, :total) "
                                + "ON CONFLICT (user_id, expenditure_date) DO UPDATE SET "
                                + "weight_kg = EXCLUDED.weight_kg, height_cm = EXCLUDED.height_cm, "
                                + "birth_date = EXCLUDED.birth_date, calculation_sex = EXCLUDED.calculation_sex, "
                                + "calculation_mode = EXCLUDED.calculation_mode, activity_intensity = EXCLUDED.activity_intensity, "
                                + "activity_factor = EXCLUDED.activity_factor, activity_calories = EXCLUDED.activity_calories, "
                                + "basal_calories = EXCLUDED.basal_calories, total_calories = EXCLUDED.total_calories, "
                                + "updated_at = CURRENT_TIMESTAMP")
                .unwrap(NativeQuery.class);
        query
                .setParameter("id", UUID.randomUUID())
                .setParameter("userId", userId)
                .setParameter("date", request.date())
                .setParameter("weight", request.weightKg(), BigDecimal.class)
                .setParameter("height", request.heightCm(), BigDecimal.class)
                .setParameter("birthDate", request.birthDate(), LocalDate.class)
                .setParameter("sex", request.calculationSex() == null ? null : request.calculationSex().name(), String.class)
                .setParameter("mode", request.mode().name())
                .setParameter("intensity", request.activityIntensity() == null ? null : request.activityIntensity().name(), String.class)
                .setParameter("factor", request.mode() == Mode.FACTOR
                        ? TotalEnergyExpenditure.factorFor(request.activityIntensity()) : null, BigDecimal.class)
                .setParameter("activityCalories", request.activityCalories(), BigDecimal.class)
                .setParameter("basal", calculation.basalCalories(), BigDecimal.class)
                .setParameter("total", calculation.totalCalories(), BigDecimal.class)
                .executeUpdate();
        return find(userId, request.date()).orElseThrow();
    }

    public Optional<DailyEnergyRecord> find(UUID userId, LocalDate date) {
        return entityManager.createQuery(
                        "SELECT entry FROM DailyEnergyExpenditure entry WHERE entry.user.id = :userId AND entry.date = :date",
                        DailyEnergyExpenditure.class)
                .setParameter("userId", userId)
                .setParameter("date", date)
                .setMaxResults(1)
                .getResultList().stream().findFirst()
                .map(entry -> new DailyEnergyRecord(entry.date, entry.weightKg, entry.heightCm, entry.birthDate,
                        entry.calculationSex, entry.mode, entry.activityIntensity, entry.activityFactor,
                        entry.activityCalories, entry.basalCalories, entry.totalCalories, entry.createdAt, entry.updatedAt));
    }
}