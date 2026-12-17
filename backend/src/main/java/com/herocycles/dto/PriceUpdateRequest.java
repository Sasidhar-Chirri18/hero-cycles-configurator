package com.herocycles.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record PriceUpdateRequest(
        @NotNull(message = "New price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than zero")
        @Digits(integer = 10, fraction = 2, message = "Price can have at most 10 integer digits and 2 decimal places")
        BigDecimal price,

        @Size(max = 255, message = "Change reason must be at most 255 characters")
        String changeReason
) {}
