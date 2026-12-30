package com.productorder.app.service;

import com.productorder.app.dto.request.CartItemRequest;
import com.productorder.app.dto.request.CartItemUpdateRequest;
import com.productorder.app.dto.response.CartResponse;

public interface CartService {

    CartResponse getCart(Long userId);

    CartResponse addItem(Long userId, CartItemRequest request);

    CartResponse updateItem(Long userId, Long itemId, CartItemUpdateRequest request);

    CartResponse removeItem(Long userId, Long itemId);
}
