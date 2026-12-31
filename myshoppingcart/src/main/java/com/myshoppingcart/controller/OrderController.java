package com.myshoppingcart.controller;

import com.myshoppingcart.dto.CheckoutRequest;
import com.myshoppingcart.dto.OrderResponse;
import com.myshoppingcart.dto.VerifyPaymentRequest;
import com.myshoppingcart.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.razorpay.RazorpayException;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // CREATE ORDER / CHECKOUT
    @PostMapping("/{userId}/checkout")
    public ResponseEntity<OrderResponse> checkout(
            @PathVariable Long userId,
            @Valid @RequestBody CheckoutRequest request)
            throws RazorpayException {

        return ResponseEntity.ok(
                orderService.checkout(userId, request));
    }

    // VERIFY PAYMENT
    @PostMapping("/{userId}/verify-payment")
    public ResponseEntity<OrderResponse> verifyPayment(
            @PathVariable Long userId,
            @Valid @RequestBody VerifyPaymentRequest request)
            throws RazorpayException {

        return ResponseEntity.ok(
                orderService.verifyPayment(userId, request));
    }

    // GET ALL ORDERS
    @GetMapping("/{userId}")
    public ResponseEntity<List<OrderResponse>> getOrders(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                orderService.getOrders(userId));
    }

    // GET SINGLE ORDER
    @GetMapping("/{userId}/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(
            @PathVariable Long userId,
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                orderService.getOrder(userId, orderId));
    }

    // CANCEL ORDER
    @PostMapping("/{userId}/{orderId}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            @PathVariable Long userId,
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                orderService.cancelOrder(userId, orderId));
    }
}