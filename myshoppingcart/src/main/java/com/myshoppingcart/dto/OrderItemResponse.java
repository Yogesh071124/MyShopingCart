package com.myshoppingcart.dto;

import java.math.BigDecimal;

public record OrderItemResponse(

        Long productId,
        String productName,
        String brand,
        String imageUrl,
        BigDecimal price,
        Integer quantity,
        BigDecimal totalPrice

) {}