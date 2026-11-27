package com.dieta.personal.service;

import java.math.BigDecimal;

import com.dieta.personal.dto.EnergyExpenditureRequest;
import com.dieta.personal.dto.EnergyExpenditureResponse;
import com.dieta.personal.dto.PersonalDataRecord;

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

    public static EnergyExpenditureRequest applyPersonalData(
            EnergyExpenditureRequest request, PersonalDataRecord personalData) {
        if (personalData == null) {
            return request;
        }
        return new EnergyExpenditureRequest(
                request.date(),
                request.weightKg() != null ? request.weightKg() : personalData.weightKg(),
                request.heightCm() != null ? request.heightCm() : personalData.heightCm(),
                request.birthDate() != null ? request.birthDate() : personalData.birthDate(),
                request.calculationSex() != null ? request.calculationSex() : personalData.calculationSex(),
                request.mode(),
                request.mode() == EnergyExpenditureRequest.Mode.MANUAL
                        ? null
                        : (request.activityIntensity() != null
                                ? request.activityIntensity()
                                : personalData.activityIntensity()),
                request.activityCalories());
    }
}