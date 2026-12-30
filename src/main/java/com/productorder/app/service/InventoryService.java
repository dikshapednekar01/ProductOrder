package com.productorder.app.service;

import com.productorder.app.dto.request.InventoryUpdateRequest;
import com.productorder.app.dto.response.InventoryResponse;

import java.util.List;

public interface InventoryService {

    List<InventoryResponse> getAllInventory();

    InventoryResponse updateInventory(Long productId, InventoryUpdateRequest request);
}
