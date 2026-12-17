package com.herocycles.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record PricingCalculationRequest(
        @NotEmpty(message = "At least one component must be selected")
        List<Long> componentIds
) {}
