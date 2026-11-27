package com.dieta.personal.service;

import java.math.BigDecimal;

import com.dieta.personal.dto.EnergyExpenditureRequest;
import com.dieta.personal.dto.EnergyExpenditureResponse;

public final class DailyEnergyCalculator {
    private DailyEnergyCalculator() {
    }

    public static EnergyExpenditureResponse calculate(EnergyExpenditureRequest request) {
        if (request.mode() == null || request.date() == null
                || (request.mode() == EnergyExpenditureRequest.Mode.FACTOR && request.activityCalories() != null)
                || (request.mode() == EnergyExpenditureRequest.Mode.MANUAL && request.activityIntensity() != null)) {
            throw new IllegalArgumentException("Invalid calculation mode");
        }

        BigDecimal basalCalories = MifflinStJeor.calculate(request.weightKg(), request.heightCm(),
                request.birthDate(), request.calculationSex(), request.date()).orElse(null);
        BigDecimal totalCalories = switch (request.mode()) {
            case FACTOR -> TotalEnergyExpenditure.withActivityFactor(basalCalories, request.activityIntensity()).orElse(null);
            case MANUAL -> TotalEnergyExpenditure.withManualActivity(basalCalories, request.activityCalories()).orElse(null);
        };
        return new EnergyExpenditureResponse(request.date(), basalCalories, totalCalories);
    }
}