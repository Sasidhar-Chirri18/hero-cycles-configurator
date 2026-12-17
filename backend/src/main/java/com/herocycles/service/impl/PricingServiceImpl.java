package com.herocycles.service.impl;

import com.herocycles.dto.PricingCalculationRequest;
import com.herocycles.dto.PricingCalculationResponse;
import com.herocycles.dto.PricingLineItemResponse;
import com.herocycles.entity.*;
import com.herocycles.exception.BusinessValidationException;
import com.herocycles.exception.ResourceNotFoundException;
import com.herocycles.repository.ComponentRepository;
import com.herocycles.repository.PriceHistoryRepository;
import com.herocycles.service.PricingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class PricingServiceImpl implements PricingService {

    private static final List<ComponentType> REQUIRED_TYPES = List.of(
            ComponentType.FRAME,
            ComponentType.GEAR_SET,
            ComponentType.TYRES,
            ComponentType.BRAKES
    );

    private final ComponentRepository componentRepository;
    private final PriceHistoryRepository priceHistoryRepository;

    public PricingServiceImpl(ComponentRepository componentRepository,
                              PriceHistoryRepository priceHistoryRepository) {
        this.componentRepository = componentRepository;
        this.priceHistoryRepository = priceHistoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PricingCalculationResponse calculatePricing(PricingCalculationRequest request) {
        return evaluateSelection(request.componentIds());
    }

    @Override
    @Transactional(readOnly = true)
    public PricingCalculationResponse validateAndPriceForSave(List<Long> componentIds) {
        PricingCalculationResponse response = evaluateSelection(componentIds);
        if (!response.validForSave()) {
            throw new BusinessValidationException(String.join(" ", response.validationMessages()));
        }
        return response;
    }

    private PricingCalculationResponse evaluateSelection(List<Long> rawComponentIds) {
        if (rawComponentIds == null || rawComponentIds.isEmpty()) {
            throw new BusinessValidationException("At least one component must be selected.");
        }

        // Prevent duplicate component IDs in the same build
        Set<Long> uniqueIds = new LinkedHashSet<>();
        for (Long id : rawComponentIds) {
            if (id == null) {
                throw new BusinessValidationException("Component ID cannot be null.");
            }
            if (!uniqueIds.add(id)) {
                throw new BusinessValidationException("Duplicate component selection detected for ID: " + id);
            }
        }

        Map<Long, Component> componentMap = new LinkedHashMap<>();
        for (Component c : componentRepository.findAllById(uniqueIds)) {
            componentMap.put(c.getId(), c);
        }

        List<Component> selectedComponents = new ArrayList<>();
        for (Long id : uniqueIds) {
            Component comp = componentMap.get(id);
            if (comp == null) {
                throw new ResourceNotFoundException("Invalid component ID: " + id);
            }
            if (comp.getStatus() != ComponentStatus.ACTIVE) {
                throw new BusinessValidationException(
                        "Component '" + comp.getName() + "' (" + comp.getComponentCode() + ") is INACTIVE and cannot be selected."
                );
            }
            selectedComponents.add(comp);
        }

        // Enforce single selection per non-accessory component type
        EnumMap<ComponentType, Component> primaryByType = new EnumMap<>(ComponentType.class);
        for (Component comp : selectedComponents) {
            ComponentType type = comp.getComponentType();
            if (type != ComponentType.ACCESSORY) {
                if (primaryByType.containsKey(type)) {
                    throw new BusinessValidationException(
                            "Multiple components selected for category '" + type.getDisplayName() + "'. Only one is allowed."
                    );
                }
                primaryByType.put(type, comp);
            }
        }

        // Sort items in standard assembly order
        selectedComponents.sort(Comparator.comparingInt(c -> c.getComponentType().ordinal()));

        List<PricingLineItemResponse> lineItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        for (Component comp : selectedComponents) {
            Optional<PriceHistory> activeHistory = priceHistoryRepository.findActiveByComponentId(comp.getId());
            BigDecimal effectivePrice = activeHistory
                    .map(PriceHistory::getPrice)
                    .orElse(comp.getCurrentPrice())
                    .setScale(2, RoundingMode.HALF_UP);

            if (effectivePrice.compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessValidationException("Invalid effective price configured for component: " + comp.getName());
            }

            int quantity = 1;
            BigDecimal lineTotal = effectivePrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
            total = total.add(lineTotal);

            lineItems.add(new PricingLineItemResponse(
                    comp.getId(),
                    comp.getComponentCode(),
                    comp.getName(),
                    comp.getComponentType(),
                    comp.getComponentType().getDisplayName(),
                    comp.getCompatibilitySpec(),
                    effectivePrice,
                    quantity,
                    lineTotal,
                    activeHistory.map(PriceHistory::getId).orElse(null)
            ));
        }

        List<String> validationMessages = new ArrayList<>();
        for (ComponentType requiredType : REQUIRED_TYPES) {
            if (!primaryByType.containsKey(requiredType)) {
                validationMessages.add("Missing required component: " + requiredType.getDisplayName() + ".");
            }
        }

        // Compatibility check between Frame and Brakes
        Component frame = primaryByType.get(ComponentType.FRAME);
        Component brakes = primaryByType.get(ComponentType.BRAKES);
        if (frame != null && brakes != null) {
            String frameSpec = frame.getCompatibilitySpec() != null ? frame.getCompatibilitySpec().toUpperCase() : "UNIVERSAL";
            String brakeSpec = brakes.getCompatibilitySpec() != null ? brakes.getCompatibilitySpec().toUpperCase() : "UNIVERSAL";

            if ("DISC_ONLY".equals(frameSpec) && "RIM".equals(brakeSpec)) {
                validationMessages.add("Incompatible selection: '" + frame.getName()
                        + "' supports DISC brakes only, but rim brakes ('" + brakes.getName() + "') were selected.");
            } else if ("RIM_ONLY".equals(frameSpec) && "DISC".equals(brakeSpec)) {
                validationMessages.add("Incompatible selection: '" + frame.getName()
                        + "' supports RIM brakes only, but disc brakes ('" + brakes.getName() + "') were selected.");
            }
        }

        return new PricingCalculationResponse(
                lineItems,
                total,
                lineItems.size(),
                validationMessages.isEmpty(),
                validationMessages
        );
    }
}
