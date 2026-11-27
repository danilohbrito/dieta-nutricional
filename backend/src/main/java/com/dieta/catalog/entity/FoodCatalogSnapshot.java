package com.dieta.catalog.entity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "food_catalog_snapshots")
public class FoodCatalogSnapshot extends PanacheEntityBase {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "catalog_item_id", nullable = false)
    public FoodCatalogItem catalogItem;

    @CreationTimestamp
    @Column(name = "effective_at", nullable = false, updatable = false)
    public OffsetDateTime effectiveAt;

    @Column(name = "energy_kcal", precision = 10, scale = 2)
    public BigDecimal energyKcal;

    @Column(name = "protein_g", precision = 10, scale = 2)
    public BigDecimal proteinG;

    @Column(name = "carbohydrate_g", precision = 10, scale = 2)
    public BigDecimal carbohydrateG;

    @Column(name = "fat_g", precision = 10, scale = 2)
    public BigDecimal fatG;

    @Column(name = "fiber_g", precision = 10, scale = 2)
    public BigDecimal fiberG;

    @Column(name = "sodium_mg", precision = 10, scale = 2)
    public BigDecimal sodiumMg;

    @Column(name = "source_reference", length = 255)
    public String sourceReference;
}
