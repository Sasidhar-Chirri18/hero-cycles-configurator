package com.herocycles.controller;

import com.herocycles.dto.*;
import com.herocycles.entity.ComponentStatus;
import com.herocycles.entity.ComponentType;
import com.herocycles.service.ComponentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/components")
public class ComponentController {

    private final ComponentService componentService;

    public ComponentController(ComponentService componentService) {
        this.componentService = componentService;
    }

    @GetMapping
    public ResponseEntity<List<ComponentResponse>> getComponents(
            @RequestParam(required = false) ComponentType type,
            @RequestParam(required = false) ComponentStatus status,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(componentService.getComponents(type, status, search));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComponentResponse> getComponentById(@PathVariable Long id) {
        return ResponseEntity.ok(componentService.getComponentById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ComponentResponse> createComponent(
            @Valid @RequestBody ComponentCreateRequest request,
            Authentication authentication) {
        ComponentResponse created = componentService.createComponent(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ComponentResponse> updateComponent(
            @PathVariable Long id,
            @Valid @RequestBody ComponentUpdateRequest request) {
        return ResponseEntity.ok(componentService.updateComponent(id, request));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ComponentResponse> updateComponentStatus(
            @PathVariable Long id,
            @Valid @RequestBody ComponentStatusUpdateRequest request) {
        return ResponseEntity.ok(componentService.updateComponentStatus(id, request));
    }

    @PutMapping("/{id}/price")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ComponentResponse> updateComponentPrice(
            @PathVariable Long id,
            @Valid @RequestBody PriceUpdateRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(componentService.updateComponentPrice(id, request, authentication.getName()));
    }

    @GetMapping("/{id}/price-history")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PriceHistoryResponse>> getPriceHistory(@PathVariable Long id) {
        return ResponseEntity.ok(componentService.getPriceHistory(id));
    }
}
