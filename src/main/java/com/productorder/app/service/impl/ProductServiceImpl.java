package com.productorder.app.service.impl;

import com.productorder.app.config.MapperUtil;
import com.productorder.app.dto.request.ProductRequest;
import com.productorder.app.dto.request.ProductStatusRequest;
import com.productorder.app.dto.request.ProductUpdateRequest;
import com.productorder.app.dto.response.ProductResponse;
import com.productorder.app.entity.Category;
import com.productorder.app.entity.Inventory;
import com.productorder.app.entity.Product;
import com.productorder.app.exception.ResourceNotFoundException;
import com.productorder.app.repository.CategoryRepository;
import com.productorder.app.repository.InventoryRepository;
import com.productorder.app.repository.ProductRepository;
import com.productorder.app.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final InventoryRepository inventoryRepository;

    @Override
    public List<ProductResponse> getAllActiveProducts() {
        return productRepository.findByEnabledTrue().stream()
                .map(MapperUtil::toProductResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        return MapperUtil.toProductResponse(product);
    }

    @Override
    public List<ProductResponse> getActiveProductsByCategory(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category", "id", categoryId);
        }
        return productRepository.findByCategoryIdAndEnabledTrue(categoryId).stream()
                .map(MapperUtil::toProductResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category", "id", request.getCategoryId()));

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .enabled(true)
                .category(category)
                .build();

        product = productRepository.save(product);

        Inventory inventory = Inventory.builder()
                .product(product)
                .quantity(request.getStockQuantity())
                .build();
        inventoryRepository.save(inventory);

        // Reload to include the inventory in the response
        product = productRepository.findById(product.getId()).orElseThrow();
        return MapperUtil.toProductResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductUpdateRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category", "id", request.getCategoryId()));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCategory(category);

        return MapperUtil.toProductResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductResponse updateProductStatus(Long id, ProductStatusRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        product.setEnabled(request.getEnabled());
        return MapperUtil.toProductResponse(productRepository.save(product));
    }
}
