package com.dieta.catalog.importer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import com.dieta.catalog.dto.TacoFoodRow;

class TacoExcelReaderTest {
    @Test
    void readsTacoRowsAndKeepsMissingValuesNull() throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            var sheet = workbook.createSheet("CMVCol taco3");
            var categoryRow = sheet.createRow(3);
            categoryRow.createCell(0).setCellValue("Cereais e derivados");

            var headerRow = sheet.createRow(4);
            headerRow.createCell(0).setCellValue("Número");
            headerRow.createCell(1).setCellValue("Descrição dos alimentos");

            var foodRow = sheet.createRow(5);
            foodRow.createCell(0).setCellValue(1);
            foodRow.createCell(1).setCellValue("Arroz, integral, cozido");
            foodRow.createCell(3).setCellValue(123.534);
            foodRow.createCell(5).setCellValue(2.588);
            foodRow.createCell(6).setCellValue(1.000);
            foodRow.createCell(8).setCellValue("NA");

            var missingRow = sheet.createRow(6);
            missingRow.createCell(0).setCellValue(2);
            missingRow.createCell(1).setCellValue("Outro alimento");
            missingRow.createCell(3).setCellValue("Tr");

            workbook.write(bytes);
        }

        var result = new TacoExcelReader().read(new ByteArrayInputStream(bytes.toByteArray()));

        assertEquals(2, result.size());
        TacoFoodRow first = result.get(0);
        assertEquals("1", first.sourceCode());
        assertEquals("Cereais e derivados", first.category());
        assertEquals("Arroz, integral, cozido", first.name());
        assertEquals(new BigDecimal("100.00"), first.weightG());
        assertEquals(0, new BigDecimal("123.534").compareTo(first.energyKcal()));
        assertEquals(0, new BigDecimal("2.588").compareTo(first.proteinG()));
        assertEquals(0, new BigDecimal("1.000").compareTo(first.fatG()));
        assertNull(first.carbohydrateG());

        TacoFoodRow second = result.get(1);
        assertNull(second.energyKcal());
    }
}
