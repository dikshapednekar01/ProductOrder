package com.productorder.app.service.impl;

import com.productorder.app.config.MapperUtil;
import com.productorder.app.dto.request.UpdateRoleRequest;
import com.productorder.app.dto.response.UserResponse;
import com.productorder.app.entity.Role;
import com.productorder.app.entity.User;
import com.productorder.app.exception.BadRequestException;
import com.productorder.app.exception.ResourceNotFoundException;
import com.productorder.app.repository.RoleRepository;
import com.productorder.app.repository.UserRepository;
import com.productorder.app.service.UserManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserManagementServiceImpl implements UserManagementService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Override
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(MapperUtil::toUserResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserResponse updateUserRole(Long userId, UpdateRoleRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Role.RoleName roleName;
        try {
            roleName = Role.RoleName.valueOf("ROLE_" + request.getRoleName().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException(
                    "Invalid role: '" + request.getRoleName() +
                    "'. Accepted values: USER, ADMIN, SUPER_ADMIN");
        }

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Role", "name", roleName.name()));

        user.setRoles(Set.of(role));
        return MapperUtil.toUserResponse(userRepository.save(user));
    }
}
