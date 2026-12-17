package com.herocycles.dto;

import com.herocycles.entity.ComponentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ComponentUpdateRequest(
        @NotBlank(message = "Component name is required")
        @Size(max = 120, message = "Component name must be at most 120 characters")
        String name,

        @NotNull(message = "Component type is required")
        ComponentType componentType,

        @Size(max = 2000, message = "Description must be at most 2000 characters")
        String description,

        @Size(max = 60, message = "Compatibility spec must be at most 60 characters")
        String compatibilitySpec
) {}
