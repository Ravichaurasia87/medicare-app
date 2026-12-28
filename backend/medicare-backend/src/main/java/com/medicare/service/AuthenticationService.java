package com.medicare.service;

import com.medicare.dto.ApiDtos.AuthResponse;
import com.medicare.dto.ApiDtos.LoginRequest;
import com.medicare.dto.ApiDtos.RegisterRequest;
import com.medicare.dto.ApiDtos.UserResponse;

public interface AuthenticationService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    UserResponse currentUser(String email);
}
