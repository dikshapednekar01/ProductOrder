package com.productorder.app.service;

import com.productorder.app.dto.request.UpdateRoleRequest;
import com.productorder.app.dto.response.UserResponse;

import java.util.List;

public interface UserManagementService {

    List<UserResponse> getAllUsers();

    UserResponse updateUserRole(Long userId, UpdateRoleRequest request);
}
