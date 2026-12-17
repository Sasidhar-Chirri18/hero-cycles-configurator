package com.herocycles.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ConfigurationCreateRequest(
        @NotBlank(message = "Configuration name is required")
        @Size(max = 150, message = "Configuration name must be at most 150 characters")
        String configurationName,

        @NotEmpty(message = "Selected components are required")
        List<Long> componentIds,

        @Size(max = 500, message = "Notes must be at most 500 characters")
        String notes
) {}
