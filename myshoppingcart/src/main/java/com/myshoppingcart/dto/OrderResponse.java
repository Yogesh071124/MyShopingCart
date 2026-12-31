package com.myshoppingcart.dto;

import com.myshoppingcart.entity.OrderStatus;
import com.myshoppingcart.entity.PaymentMethod;
import com.myshoppingcart.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(

        Long orderId,
        Long userId,
        BigDecimal totalAmount,
        String currency,
        OrderStatus orderStatus,
        PaymentMethod paymentMethod,
        PaymentStatus paymentStatus,
        String razorpayOrderId,
        String razorpayKeyId,
        String fullName,
        String mobile,
        String pincode,
        String city,
        String state,
        String houseAddress,
        List<OrderItemResponse> items,
        LocalDateTime createdAt

) {}