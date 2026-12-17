package com.herocycles.dto;

import com.herocycles.entity.ComponentType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ComponentCreateRequest(
        @NotBlank(message = "Component code is required")
        @Size(max = 32, message = "Component code must be at most 32 characters")
        String componentCode,

        @NotBlank(message = "Component name is required")
        @Size(max = 120, message = "Component name must be at most 120 characters")
        String name,

        @NotNull(message = "Component type is required")
        ComponentType componentType,

        @Size(max = 2000, message = "Description must be at most 2000 characters")
        String description,

        @Size(max = 60, message = "Compatibility spec must be at most 60 characters")
        String compatibilitySpec,

        @NotNull(message = "Initial price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than zero")
        @Digits(integer = 10, fraction = 2, message = "Price can have at most 10 integer digits and 2 decimal places")
        BigDecimal price,

        @Size(max = 255, message = "Change reason must be at most 255 characters")
        String changeReason
) {}
