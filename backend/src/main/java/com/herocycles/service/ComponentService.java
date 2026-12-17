package com.herocycles.service;

import com.herocycles.dto.*;
import com.herocycles.entity.ComponentStatus;
import com.herocycles.entity.ComponentType;

import java.util.List;

public interface ComponentService {
    List<ComponentResponse> getComponents(ComponentType type, ComponentStatus status, String search);
    ComponentResponse getComponentById(Long id);
    ComponentResponse createComponent(ComponentCreateRequest request, String adminUsername);
    ComponentResponse updateComponent(Long id, ComponentUpdateRequest request);
    ComponentResponse updateComponentStatus(Long id, ComponentStatusUpdateRequest request);
    ComponentResponse updateComponentPrice(Long id, PriceUpdateRequest request, String adminUsername);
    List<PriceHistoryResponse> getPriceHistory(Long id);
}
