package com.dieta.personal.service;

import java.math.BigDecimal;
import java.util.List;

import com.dieta.authentication.entity.PersonalData.ActivityIntensity;

public final class ActivityLevelOptions {
    public record Option(ActivityIntensity code, String label, BigDecimal factor, String description) {
    }

    private static final List<Option> OPTIONS = List.of(
            option(ActivityIntensity.SEDENTARY, "Sedentário",
                    "Pouco ou nenhum exercício estruturado e rotina majoritariamente sentada. Aumento de aproximadamente 20% sobre o metabolismo basal."),
            option(ActivityIntensity.LIGHT, "Levemente ativo",
                    "Exercícios leves de 1 a 3 vezes por semana ou rotina com caminhadas curtas. Aumento de aproximadamente 37,5% sobre o metabolismo basal."),
            option(ActivityIntensity.MODERATE, "Moderadamente ativo",
                    "Treinos moderados de 3 a 5 vezes por semana. Aumento de aproximadamente 55% sobre o metabolismo basal."),
            option(ActivityIntensity.ACTIVE, "Muito ativo",
                    "Exercícios intensos de 6 a 7 vezes por semana. Aumento de aproximadamente 72,5% sobre o metabolismo basal."),
            option(ActivityIntensity.VERY_ACTIVE, "Extremamente ativo",
                    "Treinos diários muito intensos ou trabalho físico pesado. O fator de referência 1,9 representa aumento de 90% sobre o metabolismo basal."));

    private ActivityLevelOptions() {
    }

    public static List<Option> all() {
        return OPTIONS;
    }

    private static Option option(ActivityIntensity code, String label, String description) {
        return new Option(code, label, TotalEnergyExpenditure.factorFor(code), description);
    }
}