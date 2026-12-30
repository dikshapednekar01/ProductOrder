package com.productorder.app.controller;

import com.productorder.app.dto.request.CheckoutRequest;
import com.productorder.app.dto.response.ApiResponse;
import com.productorder.app.dto.response.OrderResponse;
import com.productorder.app.security.UserDetailsImpl;
import com.productorder.app.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * POST /api/orders/checkout
     * Place an order from the authenticated user's cart.
     * Requires ROLE_USER.
     */
    @PostMapping("/checkout")
    public ResponseEntity<ApiResponse<OrderResponse>> checkout(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @Valid @RequestBody CheckoutRequest request) {

        OrderResponse order = orderService.checkout(currentUser.getId(), request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Order placed successfully.", order));
    }

    /**
     * GET /api/orders/my-orders
     * Get all orders belonging to the authenticated user.
     * Requires ROLE_USER.
     */
    @GetMapping("/my-orders")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getMyOrders(
            @AuthenticationPrincipal UserDetailsImpl currentUser) {

        return ResponseEntity.ok(
                ApiResponse.success("Orders retrieved.",
                        orderService.getUserOrders(currentUser.getId())));
    }

    /**
     * GET /api/orders/{id}
     * Get a single order by ID. Users can only see their own orders.
     * Admins and Super Admins can call this too.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @PathVariable Long id) {

        // For USER role, ownership is enforced inside the service.
        // Admin/SuperAdmin accessing this endpoint will get a 404 if not owner —
        // admins should use the super-admin endpoint for all orders.
        return ResponseEntity.ok(
                ApiResponse.success("Order retrieved.",
                        orderService.getOrderById(currentUser.getId(), id)));
    }
}
