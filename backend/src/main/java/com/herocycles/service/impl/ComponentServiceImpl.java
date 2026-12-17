package com.herocycles.service.impl;

import com.herocycles.dto.*;
import com.herocycles.entity.*;
import com.herocycles.exception.BusinessValidationException;
import com.herocycles.exception.DuplicateResourceException;
import com.herocycles.exception.ResourceNotFoundException;
import com.herocycles.repository.ComponentRepository;
import com.herocycles.repository.PriceHistoryRepository;
import com.herocycles.repository.UserRepository;
import com.herocycles.service.ComponentService;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.Predicate;

@Service
public class ComponentServiceImpl implements ComponentService {

    private final ComponentRepository componentRepository;
    private final PriceHistoryRepository priceHistoryRepository;
    private final UserRepository userRepository;

    public ComponentServiceImpl(ComponentRepository componentRepository,
                                PriceHistoryRepository priceHistoryRepository,
                                UserRepository userRepository) {
        this.componentRepository = componentRepository;
        this.priceHistoryRepository = priceHistoryRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComponentResponse> getComponents(ComponentType type, ComponentStatus status, String search) {
        String normalizedSearch = (search == null || search.isBlank()) ? null : search.trim().toLowerCase();

        Specification<Component> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (type != null) {
                predicates.add(cb.equal(root.get("componentType"), type));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (normalizedSearch != null) {
                String pattern = "%" + normalizedSearch + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("componentCode")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Sort sort = Sort.by(Sort.Order.asc("componentType"), Sort.Order.asc("name"));
        return componentRepository.findAll(spec, sort)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ComponentResponse getComponentById(Long id) {
        Component component = componentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Component not found with ID: " + id));
        return toResponse(component);
    }

    @Override
    @Transactional
    public ComponentResponse createComponent(ComponentCreateRequest request, String adminUsername) {
        String code = request.componentCode().trim().toUpperCase();
        if (componentRepository.existsByComponentCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("A component with code '" + code + "' already exists.");
        }

        BigDecimal initialPrice = normalizePrice(request.price());
        User admin = findUserByUsername(adminUsername);

        Component component = new Component();
        component.setComponentCode(code);
        component.setName(request.name().trim());
        component.setComponentType(request.componentType());
        component.setDescription(trimToNull(request.description()));
        component.setCompatibilitySpec(normalizeCompatibility(request.compatibilitySpec()));
        component.setCurrentPrice(initialPrice);
        component.setStatus(ComponentStatus.ACTIVE);

        Component saved = componentRepository.save(component);

        PriceHistory initialHistory = new PriceHistory();
        initialHistory.setComponent(saved);
        initialHistory.setPrice(initialPrice);
        initialHistory.setEffectiveFrom(LocalDateTime.now());
        initialHistory.setEffectiveTo(null);
        initialHistory.setChangedBy(admin);
        initialHistory.setChangeReason(
                trimToNull(request.changeReason()) != null ? request.changeReason().trim() : "Initial component creation"
        );
        priceHistoryRepository.save(initialHistory);

        return toResponse(saved);
    }

    @Override
    @Transactional
    public ComponentResponse updateComponent(Long id, ComponentUpdateRequest request) {
        Component component = componentRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Component not found with ID: " + id));

        component.setName(request.name().trim());
        component.setComponentType(request.componentType());
        component.setDescription(trimToNull(request.description()));
        component.setCompatibilitySpec(normalizeCompatibility(request.compatibilitySpec()));

        Component saved = componentRepository.save(component);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ComponentResponse updateComponentStatus(Long id, ComponentStatusUpdateRequest request) {
        Component component = componentRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Component not found with ID: " + id));

        component.setStatus(request.status());
        Component saved = componentRepository.save(component);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ComponentResponse updateComponentPrice(Long id, PriceUpdateRequest request, String adminUsername) {
        Component component = componentRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Component not found with ID: " + id));

        BigDecimal newPrice = normalizePrice(request.price());
        if (component.getCurrentPrice().compareTo(newPrice) == 0) {
            throw new BusinessValidationException("New price matches the current active price (₹" + newPrice + ").");
        }

        User admin = findUserByUsername(adminUsername);
        LocalDateTime transitionTime = LocalDateTime.now();

        // Close current active price record without overwriting historical pricing
        priceHistoryRepository.findActiveByComponentIdForUpdate(id)
                .ifPresent(activeRecord -> {
                    activeRecord.setEffectiveTo(transitionTime);
                    priceHistoryRepository.save(activeRecord);
                });

        // Create new active price history record
        PriceHistory nextRecord = new PriceHistory();
        nextRecord.setComponent(component);
        nextRecord.setPrice(newPrice);
        nextRecord.setEffectiveFrom(transitionTime);
        nextRecord.setEffectiveTo(null);
        nextRecord.setChangedBy(admin);
        nextRecord.setChangeReason(
                trimToNull(request.changeReason()) != null ? request.changeReason().trim() : "Admin price revision"
        );
        priceHistoryRepository.save(nextRecord);

        component.setCurrentPrice(newPrice);
        Component saved = componentRepository.save(component);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PriceHistoryResponse> getPriceHistory(Long id) {
        Component component = componentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Component not found with ID: " + id));

        return priceHistoryRepository.findAllByComponentIdWithUser(id)
                .stream()
                .map(ph -> new PriceHistoryResponse(
                        ph.getId(),
                        component.getId(),
                        component.getComponentCode(),
                        component.getName(),
                        ph.getPrice(),
                        ph.getEffectiveFrom(),
                        ph.getEffectiveTo(),
                        ph.getEffectiveTo() == null,
                        ph.getChangedBy() != null ? ph.getChangedBy().getUsername() : "system",
                        ph.getChangedBy() != null ? ph.getChangedBy().getFullName() : "System",
                        ph.getChangeReason(),
                        ph.getCreatedAt()
                ))
                .toList();
    }

    private BigDecimal normalizePrice(BigDecimal rawPrice) {
        if (rawPrice == null || rawPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessValidationException("Component price must be strictly greater than zero.");
        }
        return rawPrice.setScale(2, RoundingMode.HALF_UP);
    }

    private String normalizeCompatibility(String spec) {
        if (spec == null || spec.isBlank()) {
            return "UNIVERSAL";
        }
        return spec.trim().toUpperCase();
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private User findUserByUsername(String username) {
        return userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found: " + username));
    }

    private ComponentResponse toResponse(Component c) {
        return new ComponentResponse(
                c.getId(),
                c.getComponentCode(),
                c.getName(),
                c.getComponentType(),
                c.getComponentType().getDisplayName(),
                c.getDescription(),
                c.getCompatibilitySpec(),
                c.getCurrentPrice(),
                c.getStatus(),
                c.getCreatedAt(),
                c.getUpdatedAt()
        );
    }
}
