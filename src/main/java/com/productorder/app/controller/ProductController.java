package com.productorder.app.controller;

import com.productorder.app.dto.response.ApiResponse;
import com.productorder.app.dto.response.ProductResponse;
import com.productorder.app.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * GET /api/products
     * Public — returns all active (enabled) products.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllProducts() {
        return ResponseEntity.ok(
                ApiResponse.success("Active products retrieved.", productService.getAllActiveProducts()));
    }

    /**
     * GET /api/products/{id}
     * Public — returns a single product by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success("Product retrieved.", productService.getProductById(id)));
    }

    /**
     * GET /api/products/category/{categoryId}
     * Public — returns active products for a specific category.
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProductsByCategory(
            @PathVariable Long categoryId) {

        return ResponseEntity.ok(
                ApiResponse.success("Products retrieved.", productService.getActiveProductsByCategory(categoryId)));
    }
}
