package com.productorder.app.service.impl;

import com.productorder.app.config.MapperUtil;
import com.productorder.app.dto.request.CheckoutRequest;
import com.productorder.app.dto.response.OrderResponse;
import com.productorder.app.entity.*;
import com.productorder.app.exception.*;
import com.productorder.app.repository.*;
import com.productorder.app.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final InventoryRepository inventoryRepository;
    private final UserRepository userRepository;

    /**
     * Atomic checkout:
     *  1. Validate cart is not empty.
     *  2. Validate delivery address belongs to user.
     *  3. For each cart item, validate product is enabled and stock is sufficient.
     *  4. Deduct stock (with PESSIMISTIC_WRITE lock).
     *  5. Create order and order items.
     *  6. Clear the cart.
     * All steps run inside a single transaction — any failure rolls everything back.
     */
    @Override
    @Transactional
    public OrderResponse checkout(Long userId, CheckoutRequest request) {
        // Validate user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Validate delivery address belongs to this user
        Address address = addressRepository.findByIdAndUserId(request.getAddressId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Address not found or does not belong to current user."));

        // Fetch cart
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "userId", userId));

        if (cart.getItems().isEmpty()) {
            throw new EmptyCartException();
        }

        // --- Validate every item before touching inventory ---
        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();

            if (!product.isEnabled()) {
                throw new ProductDisabledException(product.getName());
            }

            Inventory inventory = inventoryRepository
                    .findByProductId(product.getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Inventory", "productId", product.getId()));

            if (inventory.getQuantity() < cartItem.getQuantity()) {
                throw new InsufficientStockException(
                        product.getName(), cartItem.getQuantity(), inventory.getQuantity());
            }
        }

        // --- All validations passed — now deduct stock and build order ---
        BigDecimal orderTotal = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        // Create the order shell first so we can attach items to it
        Order order = Order.builder()
                .user(user)
                .deliveryAddress(address)
                .status(Order.OrderStatus.PLACED)
                .totalAmount(BigDecimal.ZERO)   // updated below
                .orderItems(orderItems)
                .build();

        order = orderRepository.save(order);

        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            int qty = cartItem.getQuantity();

            // Acquire lock and deduct stock atomically
            Inventory inventory = inventoryRepository
                    .findByProductIdWithLock(product.getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Inventory", "productId", product.getId()));

            inventory.setQuantity(inventory.getQuantity() - qty);
            inventoryRepository.save(inventory);

            // Backend calculates price — never trust client total
            BigDecimal unitPrice = product.getPrice();
            BigDecimal subtotal  = unitPrice.multiply(BigDecimal.valueOf(qty));
            orderTotal = orderTotal.add(subtotal);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(qty)
                    .unitPrice(unitPrice)
                    .subtotal(subtotal)
                    .build();

            orderItems.add(orderItem);
        }

        order.setTotalAmount(orderTotal);
        order.setOrderItems(orderItems);
        order = orderRepository.save(order);

        // Clear cart only after successful order placement
        cart.getItems().clear();
        cartRepository.save(cart);

        return MapperUtil.toOrderResponse(order);
    }

    @Override
    public List<OrderResponse> getUserOrders(Long userId) {
        return orderRepository.findByUserIdWithItems(userId).stream()
                .map(MapperUtil::toOrderResponse)
                .collect(Collectors.toList());
    }

    @Override
    public OrderResponse getOrderById(Long userId, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found or does not belong to current user."));
        return MapperUtil.toOrderResponse(order);
    }

    @Override
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAllWithItems().stream()
                .map(MapperUtil::toOrderResponse)
                .collect(Collectors.toList());
    }
}
