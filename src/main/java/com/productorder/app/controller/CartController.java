package com.productorder.app.controller;

import com.productorder.app.dto.request.CartItemRequest;
import com.productorder.app.dto.request.CartItemUpdateRequest;
import com.productorder.app.dto.response.ApiResponse;
import com.productorder.app.dto.response.CartResponse;
import com.productorder.app.security.UserDetailsImpl;
import com.productorder.app.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class CartController {

    private final CartService cartService;

    /**
     * GET /api/cart
     * Returns the authenticated user's cart.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> getCart(
            @AuthenticationPrincipal UserDetailsImpl currentUser) {

        return ResponseEntity.ok(
                ApiResponse.success("Cart retrieved.", cartService.getCart(currentUser.getId())));
    }

    /**
     * POST /api/cart/items
     * Add a product to cart (or increment quantity if already present).
     */
    @PostMapping("/items")
    public ResponseEntity<ApiResponse<CartResponse>> addItem(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @Valid @RequestBody CartItemRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success("Item added to cart.",
                        cartService.addItem(currentUser.getId(), request)));
    }

    /**
     * PUT /api/cart/items/{itemId}
     * Update the quantity of a cart item.
     */
    @PutMapping("/items/{itemId}")
    public ResponseEntity<ApiResponse<CartResponse>> updateItem(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @PathVariable Long itemId,
            @Valid @RequestBody CartItemUpdateRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success("Cart item updated.",
                        cartService.updateItem(currentUser.getId(), itemId, request)));
    }

    /**
     * DELETE /api/cart/items/{itemId}
     * Remove a specific item from the cart.
     */
    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<ApiResponse<CartResponse>> removeItem(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @PathVariable Long itemId) {

        return ResponseEntity.ok(
                ApiResponse.success("Item removed from cart.",
                        cartService.removeItem(currentUser.getId(), itemId)));
    }
}
