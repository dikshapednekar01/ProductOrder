package com.productorder.app.controller;

import com.productorder.app.dto.response.ApiResponse;
import com.productorder.app.dto.response.CategoryResponse;
import com.productorder.app.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * GET /api/categories
     * Public — list all categories.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAllCategories() {
        return ResponseEntity.ok(
                ApiResponse.success("Categories retrieved.", categoryService.getAllCategories()));
    }
}
