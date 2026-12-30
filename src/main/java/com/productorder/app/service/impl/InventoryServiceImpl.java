package com.productorder.app.service.impl;

import com.productorder.app.config.MapperUtil;
import com.productorder.app.dto.request.InventoryUpdateRequest;
import com.productorder.app.dto.response.InventoryResponse;
import com.productorder.app.entity.Inventory;
import com.productorder.app.exception.ResourceNotFoundException;
import com.productorder.app.repository.InventoryRepository;
import com.productorder.app.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;

    @Override
    public List<InventoryResponse> getAllInventory() {
        return inventoryRepository.findAll().stream()
                .map(MapperUtil::toInventoryResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public InventoryResponse updateInventory(Long productId, InventoryUpdateRequest request) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory", "productId", productId));
        inventory.setQuantity(request.getQuantity());
        return MapperUtil.toInventoryResponse(inventoryRepository.save(inventory));
    }
}
