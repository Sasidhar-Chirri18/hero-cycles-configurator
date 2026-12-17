package com.herocycles.dto;

import com.herocycles.entity.ComponentStatus;
import com.herocycles.entity.ComponentType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ComponentResponse(
        Long id,
        String componentCode,
        String name,
        ComponentType componentType,
        String componentTypeLabel,
        String description,
        String compatibilitySpec,
        BigDecimal currentPrice,
        ComponentStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
