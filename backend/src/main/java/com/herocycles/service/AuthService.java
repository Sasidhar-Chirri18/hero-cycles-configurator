package com.herocycles.service;

import com.herocycles.dto.LoginRequest;
import com.herocycles.dto.LoginResponse;
import com.herocycles.dto.RegisterRequest;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    LoginResponse register(RegisterRequest request);
}
