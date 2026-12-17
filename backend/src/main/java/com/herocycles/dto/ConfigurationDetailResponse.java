package com.herocycles.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ConfigurationDetailResponse(
        Long id,
        String configCode,
        String configurationName,
        String createdByUsername,
        String createdByFullName,
        BigDecimal totalPrice,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<ConfigurationItemResponse> items
) {}
