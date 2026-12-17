package com.herocycles.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ConfigurationSummaryResponse(
        Long id,
        String configCode,
        String configurationName,
        String createdByUsername,
        String createdByFullName,
        BigDecimal totalPrice,
        int itemCount,
        String notes,
        LocalDateTime createdAt
) {}
