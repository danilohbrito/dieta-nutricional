package com.dieta.personal.service;

import java.time.DateTimeException;
import java.time.ZoneId;

public final class TimezoneValidator {
    private TimezoneValidator() {
    }

    public static boolean isValid(String timezone) {
        if (timezone == null || timezone.isBlank()) {
            return false;
        }
        try {
            ZoneId zoneId = ZoneId.of(timezone.trim());
            return ZoneId.getAvailableZoneIds().contains(zoneId.getId());
        } catch (DateTimeException exception) {
            return false;
        }
    }
}
