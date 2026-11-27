package com.dieta.personal.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EnergyExpenditureResponse(LocalDate date, BigDecimal basalCalories, BigDecimal totalCalories) {
}