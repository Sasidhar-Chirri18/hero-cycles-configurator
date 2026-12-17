package com.herocycles.service;

import com.herocycles.dto.UserCreateRequest;
import com.herocycles.dto.UserResponse;
import com.herocycles.dto.UserStatusUpdateRequest;

import java.util.List;

public interface UserService {
    List<UserResponse> getAllUsers();
    UserResponse createUser(UserCreateRequest request);
    UserResponse updateUserStatus(Long id, UserStatusUpdateRequest request, String currentAdminUsername);
}
