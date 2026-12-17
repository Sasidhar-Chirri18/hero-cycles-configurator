package com.herocycles.service;

import com.herocycles.dto.ConfigurationCreateRequest;
import com.herocycles.dto.ConfigurationDetailResponse;
import com.herocycles.dto.ConfigurationSummaryResponse;
import com.herocycles.entity.Role;

import java.util.List;

public interface ConfigurationService {
    ConfigurationDetailResponse createConfiguration(ConfigurationCreateRequest request, String username);
    List<ConfigurationSummaryResponse> getConfigurations(String username, Role role, String search);
    ConfigurationDetailResponse getConfigurationById(Long id, String username, Role role);
}
