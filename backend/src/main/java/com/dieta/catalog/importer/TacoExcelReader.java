package com.dieta.catalog.importer;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.dieta.catalog.dto.TacoFoodRow;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TacoExcelReader {
    private static final BigDecimal TACO_REFERENCE_WEIGHT = new BigDecimal("100.00");

    public List<TacoFoodRow> read(Path path) throws IOException {
        try (InputStream input = Files.newInputStream(path)) {
            return read(input);
        }
    }

    public List<TacoFoodRow> read(InputStream input) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(input)) {
            Sheet sheet = workbook.getSheet("CMVCol taco3") != null
                    ? workbook.getSheet("CMVCol taco3")
                    : workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();
            List<TacoFoodRow> rows = new ArrayList<>();
            String category = null;

            for (Row row : sheet) {
                String firstColumn = text(row, 0, formatter);

                if (isCategoryRow(row, firstColumn)) {
                    category = firstColumn;
                    continue;
                }

                String sourceCode = text(row, 0, formatter);
                String name = text(row, 1, formatter);
                if (sourceCode.isBlank() || name.isBlank()) {
                    continue;
                }

                if (!sourceCode.matches("\\d+")) {
                    boolean headerRow = name.toLowerCase().contains("descrição")
                            || name.toLowerCase().contains("descricao")
                            || sourceCode.toLowerCase().startsWith("número");
                    if (headerRow) {
                        continue;
                    }
                    throw new IllegalArgumentException(
                            "Código TACO inválido na linha " + (row.getRowNum() + 1) + ": " + sourceCode);
                }

                rows.add(new TacoFoodRow(
                        sourceCode,
                        category,
                        name,
                        TACO_REFERENCE_WEIGHT,
                        decimal(row, 3),
                        decimal(row, 5),
                        decimal(row, 8),
                        decimal(row, 6)));
            }
            return rows;
        }
    }

    private boolean isCategoryRow(Row row, String firstColumn) {
        if (firstColumn.isBlank()) {
            return false;
        }
        String description = text(row, 1, new DataFormatter());
        if (!description.isBlank()) {
            return false;
        }
        try {
            Double.parseDouble(firstColumn);
            return false;
        } catch (NumberFormatException exception) {
            return row.getRowNum() >= 3;
        }
    }

    private String text(Row row, int column, DataFormatter formatter) {
        Cell cell = row.getCell(column);
        if (cell == null) {
            return "";
        }
        return formatter.formatCellValue(cell).trim();
    }

    private BigDecimal decimal(Row row, int column) {
        Cell cell = row.getCell(column);
        if (cell == null) {
            return null;
        }

        String value = new DataFormatter().formatCellValue(cell).trim();
        if (value.isBlank() || "NA".equalsIgnoreCase(value) || "Tr".equalsIgnoreCase(value)
                || "Tr*".equalsIgnoreCase(value)) {
            return null;
        }

        try {
            BigDecimal parsed;
            if (cell.getCellType() == org.apache.poi.ss.usermodel.CellType.NUMERIC) {
                parsed = BigDecimal.valueOf(cell.getNumericCellValue());
            } else {
                parsed = new BigDecimal(value.replace('.', ',').replace(',', '.'));
            }
            if (parsed.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "Valor negativo na coluna " + (column + 1)
                                + " da linha " + (row.getRowNum() + 1));
            }
            return parsed;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Valor nutricional inválido na coluna " + (column + 1)
                            + " da linha " + (row.getRowNum() + 1) + ": " + value,
                    exception);
        }
    }
}
