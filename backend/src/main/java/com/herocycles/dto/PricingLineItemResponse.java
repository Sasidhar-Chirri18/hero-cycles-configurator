package com.herocycles.dto;

import com.herocycles.entity.ComponentType;

import java.math.BigDecimal;

public record PricingLineItemResponse(
        Long componentId,
        String componentCode,
        String componentName,
        ComponentType componentType,
        String componentTypeLabel,
        String compatibilitySpec,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal lineTotal,
        Long priceHistoryId
) {}
