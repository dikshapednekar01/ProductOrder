package com.productorder.app.controller;

import com.productorder.app.dto.request.InventoryUpdateRequest;
import com.productorder.app.dto.response.ApiResponse;
import com.productorder.app.dto.response.InventoryResponse;
import com.productorder.app.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/inventory")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
public class AdminInventoryController {

    private final InventoryService inventoryService;

    /**
     * GET /api/admin/inventory
     * View stock levels for all products.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> getAllInventory() {
        return ResponseEntity.ok(
                ApiResponse.success("Inventory retrieved.", inventoryService.getAllInventory()));
    }

    /**
     * PUT /api/admin/inventory/{productId}
     * Set the stock quantity for a product.
     */
    @PutMapping("/{productId}")
    public ResponseEntity<ApiResponse<InventoryResponse>> updateInventory(
            @PathVariable Long productId,
            @Valid @RequestBody InventoryUpdateRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success("Inventory updated.",
                        inventoryService.updateInventory(productId, request)));
    }
}
