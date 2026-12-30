package com.productorder.app.service;

import com.productorder.app.dto.request.ProductRequest;
import com.productorder.app.dto.request.ProductStatusRequest;
import com.productorder.app.dto.request.ProductUpdateRequest;
import com.productorder.app.dto.response.ProductResponse;

import java.util.List;

public interface ProductService {

    List<ProductResponse> getAllActiveProducts();

    ProductResponse getProductById(Long id);

    List<ProductResponse> getActiveProductsByCategory(Long categoryId);

    ProductResponse createProduct(ProductRequest request);

    ProductResponse updateProduct(Long id, ProductUpdateRequest request);

    ProductResponse updateProductStatus(Long id, ProductStatusRequest request);
}
