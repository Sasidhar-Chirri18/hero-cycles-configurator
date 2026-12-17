package com.herocycles.dto;

import java.math.BigDecimal;
import java.util.List;

public record PricingCalculationResponse(
        List<PricingLineItemResponse> items,
        BigDecimal totalPrice,
        int itemCount,
        boolean validForSave,
        List<String> validationMessages
) {}
