package com.herocycles.dto;

import com.herocycles.entity.ComponentStatus;
import jakarta.validation.constraints.NotNull;

public record ComponentStatusUpdateRequest(
        @NotNull(message = "Status is required")
        ComponentStatus status
) {}
