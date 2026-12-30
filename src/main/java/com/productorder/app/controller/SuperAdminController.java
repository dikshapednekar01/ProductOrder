package com.productorder.app.controller;

import com.productorder.app.dto.request.UpdateRoleRequest;
import com.productorder.app.dto.response.ApiResponse;
import com.productorder.app.dto.response.OrderResponse;
import com.productorder.app.dto.response.UserResponse;
import com.productorder.app.service.OrderService;
import com.productorder.app.service.UserManagementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/super-admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class SuperAdminController {

    private final UserManagementService userManagementService;
    private final OrderService orderService;

    /**
     * GET /api/super-admin/users
     * List all registered users.
     */
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        return ResponseEntity.ok(
                ApiResponse.success("Users retrieved.", userManagementService.getAllUsers()));
    }

    /**
     * PUT /api/super-admin/users/{id}/role
     * Change a user's role (USER, ADMIN, SUPER_ADMIN).
     */
    @PutMapping("/users/{id}/role")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRoleRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success("User role updated.",
                        userManagementService.updateUserRole(id, request)));
    }

    /**
     * GET /api/super-admin/orders
     * View all orders across all users.
     */
    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getAllOrders() {
        return ResponseEntity.ok(
                ApiResponse.success("All orders retrieved.", orderService.getAllOrders()));
    }
}
