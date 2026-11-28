package com.dieta.catalog.dto;

public record TacoImportResult(
        int read,
        int createdItems,
        int updatedItems,
        int createdSnapshots,
        int unchanged) {
}
