package com.herocycles.service;

import com.herocycles.dto.PricingCalculationRequest;
import com.herocycles.dto.PricingCalculationResponse;

import java.util.List;

public interface PricingService {
    PricingCalculationResponse calculatePricing(PricingCalculationRequest request);
    PricingCalculationResponse validateAndPriceForSave(List<Long> componentIds);
}
