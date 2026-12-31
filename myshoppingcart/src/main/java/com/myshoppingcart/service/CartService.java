
package com.myshoppingcart.service;

import com.myshoppingcart.dto.*;
import com.myshoppingcart.entity.*;
import com.myshoppingcart.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            ProductVariantRepository variantRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
    }

    private Cart getOrCreateCart(Long userId) {

        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {

                    User user = userRepository.findById(userId)
                            .orElseThrow(() ->
                                    new RuntimeException("User not found: " + userId));

                    Cart cart = new Cart();
                    cart.setUser(user);

                    return cartRepository.save(cart);
                });
    }

    public CartResponse addToCart(
            Long userId,
            AddToCartRequest request) {

        if (request.getQuantity() == null ||
                request.getQuantity() < 1) {
            throw new IllegalArgumentException(
                    "Quantity must be at least 1");
        }

        Cart cart = getOrCreateCart(userId);

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() ->
                        new RuntimeException("Product not found"));

        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new IllegalArgumentException(
                    "Product is not available");
        }

        ProductVariant variant = null;
        Integer availableStock;

        if (request.getVariantId() != null) {

            variant = variantRepository.findById(request.getVariantId())
                    .orElseThrow(() ->
                            new RuntimeException("Product variant not found"));

            if (!variant.getProduct().getId().equals(product.getId())) {
                throw new IllegalArgumentException(
                        "Variant does not belong to this product");
            }

            if (!Boolean.TRUE.equals(variant.getActive())) {
                throw new IllegalArgumentException(
                        "Selected variant is not available");
            }

            availableStock = variant.getStockQuantity();

        } else {
            availableStock = product.getStockQuantity();
        }

        if (availableStock == null ||
                request.getQuantity() > availableStock) {
            throw new IllegalArgumentException(
                    "Requested quantity exceeds available stock");
        }

        CartItem item;

        if (variant != null) {

            item = cartItemRepository
                    .findByCartIdAndProductIdAndVariantId(
                            cart.getId(),
                            product.getId(),
                            variant.getId())
                    .orElse(null);

        } else {

            item = cartItemRepository
                    .findByCartIdAndProductIdAndVariantIsNull(
                            cart.getId(),
                            product.getId())
                    .orElse(null);
        }

        if (item == null) {

            item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setVariant(variant);
            item.setQuantity(request.getQuantity());
            item.setPrice(product.getPrice());

        } else {

            int newQuantity =
                    item.getQuantity() + request.getQuantity();

            if (newQuantity > availableStock) {
                throw new IllegalArgumentException(
                        "Requested quantity exceeds available stock");
            }

            item.setQuantity(newQuantity);
            item.setPrice(product.getPrice());
        }

        cartItemRepository.save(item);

        return getCart(userId);
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(Long userId) {

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new RuntimeException("Cart not found"));

        List<CartItemResponse> items =
                cartItemRepository.findByCartId(cart.getId())
                        .stream()
                        .map(this::mapToCartItemResponse)
                        .toList();

        BigDecimal totalAmount = items.stream()
                .map(CartItemResponse::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int totalItems = items.stream()
                .mapToInt(CartItemResponse::getQuantity)
                .sum();

        return new CartResponse(
                cart.getId(),
                cart.getUser().getId(),
                items,
                totalItems,
                totalAmount
        );
    }

    public CartResponse updateQuantity(
            Long userId,
            Long itemId,
            UpdateCartItemRequest request) {

        if (request.getQuantity() == null ||
                request.getQuantity() < 1) {
            throw new IllegalArgumentException(
                    "Quantity must be at least 1");
        }

        Cart cart = getOrCreateCart(userId);

        CartItem item = cartItemRepository
                .findByIdAndCartId(itemId, cart.getId())
                .orElseThrow(() ->
                        new RuntimeException("Cart item not found"));

        Product product = item.getProduct();

        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new IllegalArgumentException(
                    "Product is not available");
        }

        Integer availableStock;

        if (item.getVariant() != null) {

            ProductVariant variant = item.getVariant();

            if (!Boolean.TRUE.equals(variant.getActive())) {
                throw new IllegalArgumentException(
                        "Selected variant is not available");
            }

            availableStock = variant.getStockQuantity();

        } else {
            availableStock = product.getStockQuantity();
        }

        if (availableStock == null ||
                request.getQuantity() > availableStock) {
            throw new IllegalArgumentException(
                    "Requested quantity exceeds available stock");
        }

        item.setQuantity(request.getQuantity());
        item.setPrice(product.getPrice());

        cartItemRepository.save(item);

        return getCart(userId);
    }

    public CartResponse removeItem(
            Long userId,
            Long itemId) {

        Cart cart = getOrCreateCart(userId);

        CartItem item = cartItemRepository
                .findByIdAndCartId(itemId, cart.getId())
                .orElseThrow(() ->
                        new RuntimeException("Cart item not found"));

        cartItemRepository.delete(item);

        return getCart(userId);
    }

    public void clearCart(Long userId) {

        Cart cart = getOrCreateCart(userId);

        cartItemRepository.deleteByCartId(cart.getId());
    }

    private CartItemResponse mapToCartItemResponse(
            CartItem item) {

        BigDecimal totalPrice = item.getPrice()
                .multiply(BigDecimal.valueOf(item.getQuantity()));

        Product product = item.getProduct();
        ProductVariant variant = item.getVariant();

        return new CartItemResponse(
                item.getId(),
                product.getId(),
                variant != null ? variant.getId() : null,
                product.getName(),
                product.getBrand(),
                product.getImageUrl(),
                variant != null ? variant.getSizeValue() : null,
                variant != null ? variant.getSizeSystem() : null,
                variant != null ? variant.getColorName() : null,
                item.getPrice(),
                item.getQuantity(),
                totalPrice
        );
    }
}