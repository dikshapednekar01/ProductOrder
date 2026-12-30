package com.productorder.app.service;

import com.productorder.app.dto.request.LoginRequest;
import com.productorder.app.dto.request.RegisterRequest;
import com.productorder.app.dto.response.AuthResponse;
import com.productorder.app.dto.response.UserResponse;

public interface AuthService {

    UserResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
