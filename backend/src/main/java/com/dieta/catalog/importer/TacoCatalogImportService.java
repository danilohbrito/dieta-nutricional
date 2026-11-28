package com.dieta.catalog.importer;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;

import com.dieta.catalog.dto.TacoFoodRow;
import com.dieta.catalog.dto.TacoImportResult;
import com.dieta.catalog.entity.FoodCatalogItem;
import com.dieta.catalog.entity.FoodCatalogSnapshot;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class TacoCatalogImportService {
    public static final String SOURCE_NAME = "TACO";
    public static final String SOURCE_VERSION = "4ª edição";

    @Inject
    TacoExcelReader reader;

    @Inject
    EntityManager entityManager;

    @Transactional
    public TacoImportResult importFile(Path path) throws IOException {
        List<TacoFoodRow> rows = reader.read(path);
        return importRows(rows, path.getFileName().toString());
    }

    @Transactional
    public TacoImportResult importStream(InputStream input, String sourceReference) throws IOException {
        List<TacoFoodRow> rows = reader.read(input);
        return importRows(rows, sourceReference);
    }

    private TacoImportResult importRows(List<TacoFoodRow> rows, String sourceReference) {
        int createdItems = 0;
        int updatedItems = 0;
        int createdSnapshots = 0;
        int unchanged = 0;

        for (TacoFoodRow row : rows) {
            validateRow(row);

            FoodCatalogItem item = entityManager.createQuery(
                            "SELECT item FROM FoodCatalogItem item "
                                    + "WHERE item.sourceName = :sourceName "
                                    + "AND item.sourceCode = :sourceCode",
                            FoodCatalogItem.class)
                    .setParameter("sourceName", SOURCE_NAME)
                    .setParameter("sourceCode", row.sourceCode())
                    .setMaxResults(1)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);

            if (item == null) {
                item = new FoodCatalogItem();
                item.sourceName = SOURCE_NAME;
                item.sourceCode = row.sourceCode();
                item.sourceVersion = SOURCE_VERSION;
                item.category = normalizeCategory(row.category());
                item.name = row.name();
                item.weightG = row.weightG();
                item.active = true;
                entityManager.persist(item);
                createdItems++;
            } else {
                boolean changed = false;
                changed |= updateField(item.sourceVersion, SOURCE_VERSION);
                changed |= updateField(item.category, normalizeCategory(row.category()));
                changed |= updateField(item.name, row.name());
                changed |= updateBigDecimal(item.weightG, row.weightG());

                if (changed) {
                    item.sourceVersion = SOURCE_VERSION;
                    item.category = normalizeCategory(row.category());
                    item.name = row.name();
                    item.weightG = row.weightG();
                    item.deletedAt = null;
                    item.active = true;
                    updatedItems++;
                }
            }

            FoodCatalogSnapshot latest = entityManager.createQuery(
                            "SELECT snapshot FROM FoodCatalogSnapshot snapshot "
                                    + "WHERE snapshot.catalogItem = :item "
                                    + "ORDER BY snapshot.effectiveAt DESC",
                            FoodCatalogSnapshot.class)
                    .setParameter("item", item)
                    .setMaxResults(1)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);

            if (!sameNutrition(latest, row)) {
                FoodCatalogSnapshot snapshot = new FoodCatalogSnapshot();
                snapshot.catalogItem = item;
                snapshot.effectiveAt = OffsetDateTime.now();
                snapshot.energyKcal = row.energyKcal();
                snapshot.proteinG = row.proteinG();
                snapshot.carbohydrateG = row.carbohydrateG();
                snapshot.fatG = row.fatG();
                snapshot.fiberG = null;
                snapshot.sodiumMg = null;
                snapshot.sourceReference = SOURCE_VERSION + " - " + sourceReference;
                entityManager.persist(snapshot);
                createdSnapshots++;
            } else {
                unchanged++;
            }
        }

        return new TacoImportResult(rows.size(), createdItems, updatedItems,
                createdSnapshots, unchanged);
    }

    private void validateRow(TacoFoodRow row) {
        if (row == null
                || row.sourceCode() == null
                || !row.sourceCode().matches("\\d+")
                || row.name() == null
                || row.name().isBlank()) {
            throw new IllegalArgumentException("Linha TACO inválida: código ou nome ausente");
        }
        validateNonNegative(row.energyKcal(), "energia");
        validateNonNegative(row.proteinG(), "proteína");
        validateNonNegative(row.carbohydrateG(), "carboidrato");
        validateNonNegative(row.fatG(), "gordura");
    }

    private void validateNonNegative(BigDecimal value, String field) {
        if (value != null && value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(field + " não pode ser negativa");
        }
    }

    boolean sameNutrition(FoodCatalogSnapshot snapshot, TacoFoodRow row) {
        if (snapshot == null) {
            return false;
        }
        return equalDecimal(snapshot.energyKcal, row.energyKcal())
                && equalDecimal(snapshot.proteinG, row.proteinG())
                && equalDecimal(snapshot.carbohydrateG, row.carbohydrateG())
                && equalDecimal(snapshot.fatG, row.fatG());
    }

    private boolean equalDecimal(BigDecimal first, BigDecimal second) {
        if (first == null || second == null) {
            return first == second;
        }
        return first.compareTo(second) == 0;
    }

    private boolean updateBigDecimal(BigDecimal first, BigDecimal second) {
        return !equalDecimal(first, second);
    }

    private boolean updateField(String first, String second) {
        return !Objects.equals(first, second);
    }

    private String normalizeCategory(String category) {
        return category == null || category.isBlank() ? null : category.trim();
    }
}
