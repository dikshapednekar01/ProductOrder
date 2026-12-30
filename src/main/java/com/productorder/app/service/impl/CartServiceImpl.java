package com.productorder.app.service.impl;

import com.productorder.app.config.MapperUtil;
import com.productorder.app.dto.request.CartItemRequest;
import com.productorder.app.dto.request.CartItemUpdateRequest;
import com.productorder.app.dto.response.CartItemResponse;
import com.productorder.app.dto.response.CartResponse;
import com.productorder.app.entity.Cart;
import com.productorder.app.entity.CartItem;
import com.productorder.app.entity.Product;
import com.productorder.app.exception.BadRequestException;
import com.productorder.app.exception.ResourceNotFoundException;
import com.productorder.app.exception.UnauthorizedAccessException;
import com.productorder.app.repository.CartItemRepository;
import com.productorder.app.repository.CartRepository;
import com.productorder.app.repository.ProductRepository;
import com.productorder.app.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    @Override
    public CartResponse getCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        return buildCartResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse addItem(Long userId, CartItemRequest request) {
        Cart cart = getOrCreateCart(userId);

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product", "id", request.getProductId()));

        if (!product.isEnabled()) {
            throw new BadRequestException(
                    "Product '" + product.getName() + "' is currently unavailable.");
        }

        Optional<CartItem> existingItem = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), product.getId());

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
            cartItemRepository.save(item);
        } else {
            CartItem item = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(request.getQuantity())
                    .build();
            cart.getItems().add(cartItemRepository.save(item));
        }

        return buildCartResponse(cartRepository.findById(cart.getId()).orElseThrow());
    }

    @Override
    @Transactional
    public CartResponse updateItem(Long userId, Long itemId, CartItemUpdateRequest request) {
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", itemId));

        if (!item.getCart().getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("You do not own this cart item.");
        }

        item.setQuantity(request.getQuantity());
        cartItemRepository.save(item);

        Cart cart = cartRepository.findByUserId(userId).orElseThrow();
        return buildCartResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse removeItem(Long userId, Long itemId) {
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", itemId));

        if (!item.getCart().getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("You do not own this cart item.");
        }

        cartItemRepository.delete(item);

        Cart cart = cartRepository.findByUserId(userId).orElseThrow();
        return buildCartResponse(cart);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    // Safety net: cart is normally created at registration
                    com.productorder.app.entity.User user =
                            new com.productorder.app.entity.User();
                    user.setId(userId);
                    Cart cart = Cart.builder().user(user).build();
                    return cartRepository.save(cart);
                });
    }

    private CartResponse buildCartResponse(Cart cart) {
        List<CartItemResponse> itemResponses = cart.getItems().stream()
                .map(MapperUtil::toCartItemResponse)
                .collect(Collectors.toList());

        BigDecimal total = itemResponses.stream()
                .map(CartItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartResponse.builder()
                .cartId(cart.getId())
                .items(itemResponses)
                .cartTotal(total)
                .build();
    }
}
