package com.productorder.app.service;

import com.productorder.app.dto.request.CheckoutRequest;
import com.productorder.app.dto.response.OrderResponse;

import java.util.List;

public interface OrderService {

    OrderResponse checkout(Long userId, CheckoutRequest request);

    List<OrderResponse> getUserOrders(Long userId);

    OrderResponse getOrderById(Long userId, Long orderId);

    List<OrderResponse> getAllOrders();
}
