package com.dieta.authentication.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "personal_data")
public class PersonalData extends PanacheEntityBase {
    public enum CalculationSex {
        MALE, FEMALE
    }

    public enum ActivityIntensity {
        SEDENTARY, LIGHT, MODERATE, ACTIVE, VERY_ACTIVE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    public User user;

    @Column(length = 50)
    public String gender;

    @Enumerated(EnumType.STRING)
    @Column(name = "calculation_sex", length = 20)
    public CalculationSex calculationSex;

    @Column(name = "weight_kg", precision = 5, scale = 2)
    public BigDecimal weightKg;

    @Column(name = "height_cm", precision = 5, scale = 2)
    public BigDecimal heightCm;

    @Column(name = "birth_date")
    public LocalDate birthDate;

    @Column(name = "body_fat_percentage", precision = 5, scale = 2)
    public BigDecimal bodyFatPercentage;

    @Column(name = "practices_activity")
    public Boolean practicesActivity;

    @Enumerated(EnumType.STRING)
    @Column(name = "activity_intensity", length = 30)
    public ActivityIntensity activityIntensity;

    @Column(name = "energy_formula", length = 50)
    public String energyFormula;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    public OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    public OffsetDateTime updatedAt;
}