package com.dieta.meal.entity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.dieta.catalog.entity.FoodCatalogItem;
import com.dieta.catalog.entity.FoodCatalogSnapshot;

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
@Table(name = "meal_consumption_items")
public class MealConsumptionItem extends PanacheEntityBase {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "consumption_id", nullable = false)
    public MealConsumption consumption;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "catalog_item_id")
    public FoodCatalogItem catalogItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "snapshot_id")
    public FoodCatalogSnapshot snapshot;

    @Column(name = "food_name_snapshot", nullable = false, length = 255)
    public String foodNameSnapshot;

    @Column(nullable = false, precision = 10, scale = 2)
    public BigDecimal quantity;

    @Enumerated(EnumType.STRING)
    @Column(name = "quantity_unit", nullable = false, length = 50)
    public PlannedMealItem.QuantityUnit quantityUnit;

    @Column(name = "household_measure", length = 255)
    public String householdMeasure;

    @Column(name = "weight_g_snapshot", precision = 8, scale = 2)
    public BigDecimal weightGSnapshot;

    @Column(name = "energy_kcal_snapshot", precision = 10, scale = 2)
    public BigDecimal energyKcalSnapshot;

    @Column(name = "protein_g_snapshot", precision = 10, scale = 2)
    public BigDecimal proteinGSnapshot;

    @Column(name = "carbohydrate_g_snapshot", precision = 10, scale = 2)
    public BigDecimal carbohydrateGSnapshot;

    @Column(name = "fat_g_snapshot", precision = 10, scale = 2)
    public BigDecimal fatGSnapshot;

    @Column(name = "fiber_g_snapshot", precision = 10, scale = 2)
    public BigDecimal fiberGSnapshot;

    @Column(name = "sodium_mg_snapshot", precision = 10, scale = 2)
    public BigDecimal sodiumMGSnapshot;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    public OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    public OffsetDateTime updatedAt;
}
