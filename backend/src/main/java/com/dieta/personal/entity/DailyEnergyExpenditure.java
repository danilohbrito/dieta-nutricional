package com.dieta.personal.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.dieta.authentication.entity.PersonalData.ActivityIntensity;
import com.dieta.authentication.entity.PersonalData.CalculationSex;
import com.dieta.authentication.entity.User;
import com.dieta.personal.dto.EnergyExpenditureRequest.Mode;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "daily_energy_expenditure")
public class DailyEnergyExpenditure extends PanacheEntityBase {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    public User user;

    @Column(name = "expenditure_date", nullable = false)
    public LocalDate date;

    @Column(name = "weight_kg", precision = 5, scale = 2)
    public BigDecimal weightKg;

    @Column(name = "height_cm", precision = 5, scale = 2)
    public BigDecimal heightCm;

    @Column(name = "birth_date")
    public LocalDate birthDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "calculation_sex", length = 20)
    public CalculationSex calculationSex;

    @Enumerated(EnumType.STRING)
    @Column(name = "calculation_mode", nullable = false, length = 10)
    public Mode mode;

    @Enumerated(EnumType.STRING)
    @Column(name = "activity_intensity", length = 30)
    public ActivityIntensity activityIntensity;

    @Column(name = "activity_factor", precision = 5, scale = 3)
    public BigDecimal activityFactor;

    @Column(name = "activity_calories", precision = 12, scale = 2)
    public BigDecimal activityCalories;

    @Column(name = "basal_calories", precision = 12, scale = 2)
    public BigDecimal basalCalories;

    @Column(name = "total_calories", precision = 12, scale = 2)
    public BigDecimal totalCalories;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    public OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    public OffsetDateTime updatedAt;
}