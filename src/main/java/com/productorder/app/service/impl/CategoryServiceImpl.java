package com.productorder.app.service.impl;

import com.productorder.app.config.MapperUtil;
import com.productorder.app.dto.request.CategoryRequest;
import com.productorder.app.dto.response.CategoryResponse;
import com.productorder.app.entity.Category;
import com.productorder.app.exception.BadRequestException;
import com.productorder.app.exception.DuplicateResourceException;
import com.productorder.app.exception.ResourceNotFoundException;
import com.productorder.app.repository.CategoryRepository;
import com.productorder.app.repository.ProductRepository;
import com.productorder.app.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Override
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(MapperUtil::toCategoryResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException(
                    "Category already exists with name: " + request.getName());
        }
        Category category = Category.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();
        return MapperUtil.toCategoryResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));

        // Allow same name on the same record; reject only if another record has this name
        categoryRepository.findByNameIgnoreCase(request.getName())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new DuplicateResourceException(
                                "Another category already has the name: " + request.getName());
                    }
                });

        category.setName(request.getName());
        category.setDescription(request.getDescription());
        return MapperUtil.toCategoryResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Category", "id", id);
        }
        if (productRepository.existsByCategoryId(id)) {
            throw new BadRequestException(
                    "Cannot delete category: products are assigned to it. " +
                    "Reassign or remove those products first.");
        }
        categoryRepository.deleteById(id);
    }
}
