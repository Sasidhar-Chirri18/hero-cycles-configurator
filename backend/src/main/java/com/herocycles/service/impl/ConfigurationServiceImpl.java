package com.herocycles.service.impl;

import com.herocycles.dto.*;
import com.herocycles.entity.*;
import com.herocycles.exception.ResourceNotFoundException;
import com.herocycles.repository.*;
import com.herocycles.service.ConfigurationService;
import com.herocycles.service.PricingService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class ConfigurationServiceImpl implements ConfigurationService {

    private final BicycleConfigurationRepository configurationRepository;
    private final ComponentRepository componentRepository;
    private final PriceHistoryRepository priceHistoryRepository;
    private final UserRepository userRepository;
    private final PricingService pricingService;

    public ConfigurationServiceImpl(BicycleConfigurationRepository configurationRepository,
                                    ComponentRepository componentRepository,
                                    PriceHistoryRepository priceHistoryRepository,
                                    UserRepository userRepository,
                                    PricingService pricingService) {
        this.configurationRepository = configurationRepository;
        this.componentRepository = componentRepository;
        this.priceHistoryRepository = priceHistoryRepository;
        this.userRepository = userRepository;
        this.pricingService = pricingService;
    }

    @Override
    @Transactional
    public ConfigurationDetailResponse createConfiguration(ConfigurationCreateRequest request, String username) {
        User user = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        // Backend independently validates compatibility, active status, and calculates authoritative total
        PricingCalculationResponse pricing = pricingService.validateAndPriceForSave(request.componentIds());

        BicycleConfiguration config = new BicycleConfiguration();
        config.setConfigCode(generateConfigCode());
        config.setConfigurationName(request.configurationName().trim());
        config.setCreatedBy(user);
        config.setTotalPrice(pricing.totalPrice());
        config.setNotes(request.notes() != null && !request.notes().isBlank() ? request.notes().trim() : null);

        for (PricingLineItemResponse line : pricing.items()) {
            Component componentRef = componentRepository.getReferenceById(line.componentId());
            PriceHistory historyRef = line.priceHistoryId() != null
                    ? priceHistoryRepository.getReferenceById(line.priceHistoryId())
                    : null;

            ConfigurationItem item = new ConfigurationItem();
            item.setComponent(componentRef);
            item.setPriceHistory(historyRef);
            item.setComponentNameSnapshot(line.componentName());
            item.setComponentTypeSnapshot(line.componentType());
            item.setUnitPrice(line.unitPrice());
            item.setQuantity(line.quantity());
            item.setLineTotal(line.lineTotal());
            config.addItem(item);
        }

        BicycleConfiguration saved = configurationRepository.save(config);
        BicycleConfiguration reloaded = configurationRepository.findDetailedById(saved.getId())
                .orElse(saved);

        return toDetailResponse(reloaded);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConfigurationSummaryResponse> getConfigurations(String username, Role role, String search) {
        String normalizedSearch = (search == null || search.isBlank()) ? null : search.trim();
        List<BicycleConfiguration> configs;

        if (role == Role.ADMIN) {
            configs = (normalizedSearch == null)
                    ? configurationRepository.findAllDetailed()
                    : configurationRepository.searchAllDetailed(normalizedSearch);
        } else {
            User user = userRepository.findByUsernameIgnoreCase(username)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
            configs = (normalizedSearch == null)
                    ? configurationRepository.findByCreatedByDetailed(user.getId())
                    : configurationRepository.searchByCreatedByDetailed(user.getId(), normalizedSearch);
        }

        return configs.stream()
                .map(bc -> new ConfigurationSummaryResponse(
                        bc.getId(),
                        bc.getConfigCode(),
                        bc.getConfigurationName(),
                        bc.getCreatedBy().getUsername(),
                        bc.getCreatedBy().getFullName(),
                        bc.getTotalPrice(),
                        bc.getItems().size(),
                        bc.getNotes(),
                        bc.getCreatedAt()
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ConfigurationDetailResponse getConfigurationById(Long id, String username, Role role) {
        BicycleConfiguration config = configurationRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bicycle configuration not found with ID: " + id));

        if (role != Role.ADMIN && !config.getCreatedBy().getUsername().equalsIgnoreCase(username)) {
            throw new AccessDeniedException("You do not have permission to view another salesperson's configuration.");
        }

        return toDetailResponse(config);
    }

    private ConfigurationDetailResponse toDetailResponse(BicycleConfiguration config) {
        List<ConfigurationItemResponse> itemResponses = config.getItems().stream()
                .sorted(Comparator.comparingInt(i -> i.getComponentTypeSnapshot().ordinal()))
                .map(item -> {
                    Component currentComp = item.getComponent();
                    var currentCatalogPrice = currentComp != null ? currentComp.getCurrentPrice() : item.getUnitPrice();
                    boolean priceChanged = currentCatalogPrice.compareTo(item.getUnitPrice()) != 0;

                    return new ConfigurationItemResponse(
                            item.getId(),
                            currentComp != null ? currentComp.getId() : null,
                            currentComp != null ? currentComp.getComponentCode() : "N/A",
                            item.getComponentNameSnapshot(),
                            item.getComponentTypeSnapshot(),
                            item.getComponentTypeSnapshot().getDisplayName(),
                            item.getUnitPrice(),
                            currentCatalogPrice,
                            item.getQuantity(),
                            item.getLineTotal(),
                            priceChanged
                    );
                })
                .toList();

        return new ConfigurationDetailResponse(
                config.getId(),
                config.getConfigCode(),
                config.getConfigurationName(),
                config.getCreatedBy().getUsername(),
                config.getCreatedBy().getFullName(),
                config.getTotalPrice(),
                config.getNotes(),
                config.getCreatedAt(),
                config.getUpdatedAt(),
                itemResponses
        );
    }

    private String generateConfigCode() {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return "HC-CFG-" + Year.now().getValue() + "-" + suffix;
    }
}
