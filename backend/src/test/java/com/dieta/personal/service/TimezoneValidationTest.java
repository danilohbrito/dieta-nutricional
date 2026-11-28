package com.dieta.personal.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.dieta.personal.util.TimezoneValidator;

class TimezoneValidationTest {
    @Test
    void acceptsIanaTimezone() {
        assertTrue(TimezoneValidator.isValid("America/Sao_Paulo"));
        assertTrue(TimezoneValidator.isValid("Europe/London"));
    }

    @Test
    void rejectsInvalidOrBlankTimezone() {
        assertFalse(TimezoneValidator.isValid(null));
        assertFalse(TimezoneValidator.isValid(""));
        assertFalse(TimezoneValidator.isValid("Not/A_Timezone"));
    }
}
