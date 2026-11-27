package com.dieta.personal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.dieta.authentication.entity.PersonalData.ActivityIntensity;
import com.dieta.authentication.entity.PersonalData.CalculationSex;
import com.dieta.personal.dto.PersonalDataRecord;

class PersonalDataRecordTest {
    @Test
    void preservesMissingPersonalValuesAsNull() {
        PersonalDataRecord record = new PersonalDataRecord(
                UUID.randomUUID(), null, null, null, null, null, null, null, null, null,
                OffsetDateTime.now(), OffsetDateTime.now());

        assertNull(record.weightKg());
        assertNull(record.heightCm());
        assertNull(record.birthDate());
        assertNull(record.calculationSex());
    }

    @Test
    void preservesPersonalDataValues() {
        UUID id = UUID.randomUUID();
        OffsetDateTime timestamp = OffsetDateTime.now();
        PersonalDataRecord record = new PersonalDataRecord(
                id, "Não binário", CalculationSex.MALE,
                new BigDecimal("70.00"), new BigDecimal("175.00"),
                LocalDate.of(1996, 11, 27), new BigDecimal("18.50"),
                true, ActivityIntensity.LIGHT, "MIFFLIN_ST_JEOR", timestamp, timestamp);

        assertEquals(id, record.id());
        assertEquals(new BigDecimal("70.00"), record.weightKg());
        assertEquals(LocalDate.of(1996, 11, 27), record.birthDate());
        assertEquals(ActivityIntensity.LIGHT, record.activityIntensity());
    }
}
