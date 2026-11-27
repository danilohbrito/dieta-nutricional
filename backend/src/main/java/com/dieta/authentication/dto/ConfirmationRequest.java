package com.dieta.authentication.dto;

public record ConfirmationRequest(String token) {
    @Override
    public String toString() {
        return "ConfirmationRequest[redacted]";
    }
}