package com.herocycles.controller;

import com.herocycles.dto.PricingCalculationRequest;
import com.herocycles.dto.PricingCalculationResponse;
import com.herocycles.service.PricingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pricing")
public class PricingController {

    private final PricingService pricingService;

    public PricingController(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    @PostMapping("/calculate")
    public ResponseEntity<PricingCalculationResponse> calculatePricing(
            @Valid @RequestBody PricingCalculationRequest request) {
        return ResponseEntity.ok(pricingService.calculatePricing(request));
    }
}
