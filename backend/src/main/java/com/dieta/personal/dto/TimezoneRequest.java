package com.dieta.personal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TimezoneRequest(
        @NotBlank @Size(max = 100) String timezone) {
}
