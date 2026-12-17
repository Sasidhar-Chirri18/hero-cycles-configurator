package com.herocycles.controller;

import com.herocycles.dto.ConfigurationCreateRequest;
import com.herocycles.dto.ConfigurationDetailResponse;
import com.herocycles.dto.ConfigurationSummaryResponse;
import com.herocycles.entity.Role;
import com.herocycles.service.ConfigurationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/configurations")
public class ConfigurationController {

    private final ConfigurationService configurationService;

    public ConfigurationController(ConfigurationService configurationService) {
        this.configurationService = configurationService;
    }

    @PostMapping
    public ResponseEntity<ConfigurationDetailResponse> createConfiguration(
            @Valid @RequestBody ConfigurationCreateRequest request,
            Authentication authentication) {
        ConfigurationDetailResponse created = configurationService.createConfiguration(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<ConfigurationSummaryResponse>> getConfigurations(
            @RequestParam(required = false) String search,
            Authentication authentication) {
        Role role = extractRole(authentication);
        return ResponseEntity.ok(configurationService.getConfigurations(authentication.getName(), role, search));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConfigurationDetailResponse> getConfigurationById(
            @PathVariable Long id,
            Authentication authentication) {
        Role role = extractRole(authentication);
        return ResponseEntity.ok(configurationService.getConfigurationById(id, authentication.getName(), role));
    }

    private Role extractRole(Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        return isAdmin ? Role.ADMIN : Role.SALESPERSON;
    }
}
