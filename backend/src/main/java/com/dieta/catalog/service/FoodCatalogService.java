package com.dieta.catalog.service;

import java.util.List;
import java.util.UUID;

import com.dieta.catalog.dto.FoodCatalogRecord;
import com.dieta.catalog.entity.FoodCatalogItem;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

@ApplicationScoped
public class FoodCatalogService {
    @Inject
    EntityManager entityManager;

    public List<FoodCatalogRecord> search(String name, String category) {
        boolean hasName = name != null && !name.isBlank();
        boolean hasCategory = category != null && !category.isBlank();
        String jpql = "SELECT item FROM FoodCatalogItem item "
                + "WHERE item.deletedAt IS NULL AND item.active = true"
                + (hasName ? " AND LOWER(item.name) LIKE LOWER(:name)" : "")
                + (hasCategory ? " AND LOWER(item.category) = LOWER(:category)" : "")
                + " ORDER BY item.name";

        var query = entityManager.createQuery(jpql, FoodCatalogItem.class);
        if (hasName) {
            query.setParameter("name", "%" + name.trim() + "%");
        }
        if (hasCategory) {
            query.setParameter("category", category.trim());
        }
        return query.getResultList().stream().map(this::toRecord).limit(100).toList();
    }

    public FoodCatalogRecord find(UUID id) {
        return entityManager.createQuery(
                        "SELECT item FROM FoodCatalogItem item WHERE item.id = :id AND item.deletedAt IS NULL AND item.active = true",
                        FoodCatalogItem.class)
                .setParameter("id", id)
                .setMaxResults(1)
                .getResultList().stream().findFirst()
                .map(this::toRecord)
                .orElse(null);
    }

    private FoodCatalogRecord toRecord(FoodCatalogItem item) {
        return new FoodCatalogRecord(item.id, item.sourceName, item.sourceCode, item.sourceVersion,
                item.category, item.name, item.weightG, item.householdMeasure, item.active);
    }
}
