
package com.myshoppingcart.service;

import com.myshoppingcart.dto.CheckoutRequest;
import com.myshoppingcart.dto.OrderItemResponse;
import com.myshoppingcart.dto.OrderResponse;
import com.myshoppingcart.dto.VerifyPaymentRequest;

import com.myshoppingcart.entity.Cart;
import com.myshoppingcart.entity.CartItem;
import com.myshoppingcart.entity.CustomerOrder;
import com.myshoppingcart.entity.OrderItem;
import com.myshoppingcart.entity.OrderStatus;
import com.myshoppingcart.entity.PaymentMethod;
import com.myshoppingcart.entity.PaymentStatus;
import com.myshoppingcart.entity.Product;
import com.myshoppingcart.entity.User;

import com.myshoppingcart.repository.CartRepository;
import com.myshoppingcart.repository.CartItemRepository;
import com.myshoppingcart.repository.OrderRepository;
import com.myshoppingcart.repository.ProductRepository;
import com.myshoppingcart.repository.UserRepository;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;

import org.json.JSONObject;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final RazorpayClient razorpayClient;

    @Value("${razorpay.key-id}")
    private String razorpayKeyId;

    @Value("${razorpay.key-secret}")
    private String razorpayKeySecret;

    public OrderService(
            OrderRepository orderRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            RazorpayClient razorpayClient) {

        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.razorpayClient = razorpayClient;
    }

    // CHECKOUT
    public OrderResponse checkout(
            Long userId,
            CheckoutRequest request) throws RazorpayException {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new RuntimeException("Cart not found"));

        List<CartItem> cartItems =
                cartItemRepository.findByCartId(cart.getId());

        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        CustomerOrder order = new CustomerOrder();

        order.setUser(user);
        order.setCurrency("INR");
        order.setFullName(request.fullName());
        order.setMobile(request.mobile());
        order.setPincode(request.pincode());
        order.setCity(request.city());
        order.setState(request.state());
        order.setHouseAddress(request.houseAddress());
        order.setPaymentMethod(request.paymentMethod());

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {

            Product product = productRepository
                    .findByIdForUpdate(cartItem.getProduct().getId())
                    .orElseThrow(() ->
                            new RuntimeException("Product not found"));

            int quantity = cartItem.getQuantity();

            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new IllegalArgumentException(
                        product.getName() + " is unavailable");
            }

            if (product.getStockQuantity() == null ||
                    product.getStockQuantity() < quantity) {
                throw new IllegalArgumentException(
                        "Insufficient stock for " + product.getName());
            }

            BigDecimal price = product.getPrice();

            BigDecimal itemTotal = price.multiply(
                    BigDecimal.valueOf(quantity));

            totalAmount = totalAmount.add(itemTotal);

            OrderItem orderItem = new OrderItem();

            orderItem.setCustomerOrder(order);
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setBrand(product.getBrand());
            orderItem.setImageUrl(product.getImageUrl());
            orderItem.setPrice(price);
            orderItem.setQuantity(quantity);
            orderItem.setTotalPrice(itemTotal);

            order.getItems().add(orderItem);

            // COD: deduct stock immediately.
            // RAZORPAY: deduct stock only after payment verification.
            if (request.paymentMethod() == PaymentMethod.COD) {

                product.setStockQuantity(
                        product.getStockQuantity() - quantity);

                productRepository.save(product);
            }
        }

        order.setTotalAmount(totalAmount);

        if (request.paymentMethod() == PaymentMethod.COD) {
            order.setOrderStatus(OrderStatus.PLACED);
            order.setPaymentStatus(PaymentStatus.COD_PENDING);
        } else {
            order.setOrderStatus(OrderStatus.PENDING_PAYMENT);
            order.setPaymentStatus(PaymentStatus.PENDING);
        }

        CustomerOrder savedOrder = orderRepository.save(order);

        if (request.paymentMethod() == PaymentMethod.RAZORPAY) {

            JSONObject options = new JSONObject();

            options.put("amount",
                    totalAmount.multiply(BigDecimal.valueOf(100))
                            .intValueExact());

            options.put("currency", "INR");
            options.put("receipt", "order_" + savedOrder.getId());

            com.razorpay.Order razorpayOrder =
                    razorpayClient.orders.create(options);

            savedOrder.setRazorpayOrderId(
                    razorpayOrder.get("id").toString());

            savedOrder = orderRepository.save(savedOrder);
        }

        // Clear cart immediately only for COD.
        // Razorpay cart remains until payment is verified.
        if (request.paymentMethod() == PaymentMethod.COD) {
            cartItemRepository.deleteByCartId(cart.getId());
        }

        return mapToOrderResponse(savedOrder);
    }

    // VERIFY RAZORPAY PAYMENT
    public OrderResponse verifyPayment(
            Long userId,
            VerifyPaymentRequest request) throws RazorpayException {

        CustomerOrder order = orderRepository
                .findByIdAndUserId(request.orderId(), userId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        if (order.getPaymentMethod() != PaymentMethod.RAZORPAY ||
                order.getPaymentStatus() != PaymentStatus.PENDING ||
                order.getOrderStatus() != OrderStatus.PENDING_PAYMENT) {

            throw new IllegalArgumentException(
                    "Order is not awaiting payment");
        }

        if (!order.getRazorpayOrderId()
                .equals(request.razorpayOrderId())) {

            throw new IllegalArgumentException(
                    "Invalid Razorpay order ID");
        }

        JSONObject attributes = new JSONObject();

        attributes.put("razorpay_order_id",
                request.razorpayOrderId());

        attributes.put("razorpay_payment_id",
                request.razorpayPaymentId());

        attributes.put("razorpay_signature",
                request.razorpaySignature());

        boolean verified = Utils.verifyPaymentSignature(
                attributes, razorpayKeySecret);

        if (!verified) {
            throw new IllegalArgumentException(
                    "Payment signature verification failed");
        }

        // Check and deduct stock after successful payment verification.
        for (OrderItem item : order.getItems()) {

            Product product = productRepository
                    .findByIdForUpdate(item.getProductId())
                    .orElseThrow(() ->
                            new RuntimeException("Product not found"));

            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new IllegalArgumentException(
                        product.getName() + " is unavailable");
            }

            if (product.getStockQuantity() == null ||
                    product.getStockQuantity() < item.getQuantity()) {

                throw new IllegalArgumentException(
                        "Insufficient stock for " + product.getName()
                                + ". Refund processing is required.");
            }

            product.setStockQuantity(
                    product.getStockQuantity() - item.getQuantity());

            productRepository.save(product);
        }

        order.setRazorpayPaymentId(
                request.razorpayPaymentId());

        order.setPaymentStatus(PaymentStatus.PAID);
        order.setOrderStatus(OrderStatus.PLACED);

        // Clear cart only after successful payment verification.
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new RuntimeException("Cart not found"));

        cartItemRepository.deleteByCartId(cart.getId());

        return mapToOrderResponse(
                orderRepository.save(order));
    }

    // GET ALL ORDERS
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrders(Long userId) {

        return orderRepository
                .findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToOrderResponse)
                .toList();
    }

    // GET SINGLE ORDER
    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long userId, Long orderId) {

        CustomerOrder order = orderRepository
                .findByIdAndUserId(orderId, userId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        return mapToOrderResponse(order);
    }

    // CANCEL ORDER
    public OrderResponse cancelOrder(Long userId, Long orderId) {

        CustomerOrder order = orderRepository
                .findByIdAndUserId(orderId, userId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "Order is already cancelled");
        }

        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            throw new IllegalArgumentException(
                    "Paid order requires refund processing");
        }

        if (order.getOrderStatus() != OrderStatus.PENDING_PAYMENT &&
                order.getPaymentStatus() != PaymentStatus.COD_PENDING) {

            throw new IllegalArgumentException(
                    "This order cannot be cancelled");
        }

        // Restore stock only for COD.
        // Razorpay pending orders have not deducted stock yet.
        if (order.getPaymentMethod() == PaymentMethod.COD) {

            for (OrderItem item : order.getItems()) {

                Product product = productRepository
                        .findByIdForUpdate(item.getProductId())
                        .orElseThrow(() ->
                                new RuntimeException("Product not found"));

                product.setStockQuantity(
                        product.getStockQuantity() + item.getQuantity());

                productRepository.save(product);
            }
        }

        order.setOrderStatus(OrderStatus.CANCELLED);
        order.setPaymentStatus(PaymentStatus.FAILED);

        return mapToOrderResponse(
                orderRepository.save(order));
    }

    // MAP ORDER RESPONSE
    private OrderResponse mapToOrderResponse(CustomerOrder order) {

        List<OrderItemResponse> items =
                order.getItems().stream()
                        .map(item -> new OrderItemResponse(
                                item.getProductId(),
                                item.getProductName(),
                                item.getBrand(),
                                item.getImageUrl(),
                                item.getPrice(),
                                item.getQuantity(),
                                item.getTotalPrice()
                        ))
                        .toList();

        return new OrderResponse(
                order.getId(),
                order.getUser().getId(),
                order.getTotalAmount(),
                order.getCurrency(),
                order.getOrderStatus(),
                order.getPaymentMethod(),
                order.getPaymentStatus(),
                order.getRazorpayOrderId(),
                order.getPaymentMethod() == PaymentMethod.RAZORPAY
                        ? razorpayKeyId : null,
                order.getFullName(),
                order.getMobile(),
                order.getPincode(),
                order.getCity(),
                order.getState(),
                order.getHouseAddress(),
                items,
                order.getCreatedAt()
        );
    }
}
