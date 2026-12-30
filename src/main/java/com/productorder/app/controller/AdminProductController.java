package com.productorder.app.controller;

import com.productorder.app.dto.request.ProductRequest;
import com.productorder.app.dto.request.ProductStatusRequest;
import com.productorder.app.dto.request.ProductUpdateRequest;
import com.productorder.app.dto.response.ApiResponse;
import com.productorder.app.dto.response.ProductResponse;
import com.productorder.app.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
public class AdminProductController {

    private final ProductService productService;

    /**
     * POST /api/admin/products
     * Create a new product with initial stock.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody ProductRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product created.", productService.createProduct(request)));
    }

    /**
     * PUT /api/admin/products/{id}
     * Update product name, description, price, and category.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductUpdateRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success("Product updated.", productService.updateProduct(id, request)));
    }

    /**
     * PATCH /api/admin/products/{id}/status
     * Enable or disable a product.
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProductStatus(
            @PathVariable Long id,
            @Valid @RequestBody ProductStatusRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success("Product status updated.",
                        productService.updateProductStatus(id, request)));
    }
}
