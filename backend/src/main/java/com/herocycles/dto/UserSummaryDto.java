package com.herocycles.dto;

import com.herocycles.entity.Role;

public record UserSummaryDto(
        Long id,
        String username,
        String email,
        String fullName,
        Role role
) {}
