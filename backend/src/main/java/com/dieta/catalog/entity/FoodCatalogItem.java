package com.dieta.catalog.entity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "food_catalog_items")
public class FoodCatalogItem extends PanacheEntityBase {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public UUID id;

    @Column(name = "source_name", nullable = false, length = 100)
    public String sourceName;

    @Column(name = "source_code", length = 100)
    public String sourceCode;

    @Column(name = "source_version", length = 50)
    public String sourceVersion;

    @Column(length = 100)
    public String category;

    @Column(nullable = false, length = 255)
    public String name;

    @Column(name = "weight_g", precision = 8, scale = 2)
    public BigDecimal weightG;

    @Column(name = "household_measure", length = 255)
    public String householdMeasure;

    @Column(nullable = false)
    public boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    public OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    public OffsetDateTime updatedAt;

    @Column(name = "deleted_at")
    public OffsetDateTime deletedAt;
}
