package com.herocycles.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PriceHistoryResponse(
        Long id,
        Long componentId,
        String componentCode,
        String componentName,
        BigDecimal price,
        LocalDateTime effectiveFrom,
        LocalDateTime effectiveTo,
        boolean current,
        String changedByUsername,
        String changedByName,
        String changeReason,
        LocalDateTime createdAt
) {}
