package com.herocycles.dto;

import com.herocycles.entity.ComponentType;

import java.math.BigDecimal;

public record ConfigurationItemResponse(
        Long id,
        Long componentId,
        String componentCode,
        String componentName,
        ComponentType componentType,
        String componentTypeLabel,
        BigDecimal unitPrice,
        BigDecimal currentCatalogPrice,
        int quantity,
        BigDecimal lineTotal,
        boolean priceChangedSinceCreation
) {}
