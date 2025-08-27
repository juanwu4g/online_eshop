package com.eshop.orderservice.service;

import com.eshop.orderservice.client.ItemClient;
import com.eshop.orderservice.client.PaymentClient;
import com.eshop.orderservice.dto.*;
import com.eshop.orderservice.entity.Order;
import com.eshop.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final ItemClient itemClient;
    private final PaymentClient paymentClient;
    private final KafkaTemplate<String, OrderEvent> orderEventKafkaTemplate;
    
    public OrderResponse createOrder(OrderRequest request) {
        // Get current user ID from JWT
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        UUID userUuid = UUID.fromString(userId);
        
        // Check item availability
        log.info("Checking item availability for itemId: {}", request.getItemId());
        ItemQuoteResponse itemQuote;
        try {
            itemQuote = itemClient.getItem(request.getItemId());
        } catch (Exception e) {
            log.error("Failed to get item quote: {}", e.getMessage());
            throw new RuntimeException("Item service unavailable");
        }
        
        if (!itemQuote.getActive() || itemQuote.getStockQuantity() < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock");
        }
        
        // Create order
        Order order = new Order();
        order.setOrderId(UUID.randomUUID());
        order.setUserId(userUuid);
        order.setItemId(request.getItemId());
        order.setQuantity(request.getQuantity());
        order.setUnitPrice(itemQuote.getPrice());
        order.setStatus("CREATED");
        order.setCreatedAt(Instant.now());
        
        Order savedOrder = orderRepository.save(order);
        log.info("Order created: {}", savedOrder.getOrderId());
        
        // Submit payment asynchronously
        try {
            PaymentRequest paymentRequest = new PaymentRequest(
                    savedOrder.getOrderId(),
                    savedOrder.getTotalAmount(),
                    "CREDIT_CARD"
            );
            
            String idempotencyKey = savedOrder.getOrderId().toString();
            paymentClient.submitPayment(idempotencyKey, paymentRequest);
            log.info("Payment submitted for order: {}", savedOrder.getOrderId());
        } catch (Exception e) {
            log.error("Failed to submit payment: {}", e.getMessage());
            // Payment will be handled asynchronously via Kafka events
        }
        
        return mapToResponse(savedOrder);
    }
    
    public List<OrderResponse> getUserOrders() {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        UUID userUuid = UUID.fromString(userId);
        
        return orderRepository.findByUserId(userUuid)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public OrderResponse getOrder(UUID orderId) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        UUID userUuid = UUID.fromString(userId);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        if (!order.getUserId().equals(userUuid)) {
            throw new RuntimeException("Access denied");
        }
        
        return mapToResponse(order);
    }
    
    public void handlePaymentEvent(PaymentEvent event) {
        UUID orderId = event.getData().getOrderId();
        
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            log.warn("Order not found for payment event: {}", orderId);
            return;
        }
        
        String newStatus = switch (event.getEventType()) {
            case "PAYMENT_COMPLETED" -> "PAID";
            case "PAYMENT_FAILED" -> "PAYMENT_FAILED";
            default -> order.getStatus();
        };
        
        if (!order.getStatus().equals(newStatus)) {
            order.setStatus(newStatus);
            orderRepository.save(order);
            log.info("Order {} status updated to: {}", orderId, newStatus);
            
            // Emit order event if paid
            if ("PAID".equals(newStatus)) {
                OrderEvent orderEvent = new OrderEvent(
                        "ORDER_PAID",
                        1,
                        Instant.now(),
                        new OrderEvent.OrderEventData(
                                order.getOrderId(),
                                order.getUserId(),
                                order.getItemId(),
                                order.getQuantity()
                        )
                );
                
                orderEventKafkaTemplate.send("orders.events", orderEvent);
                log.info("ORDER_PAID event sent for order: {}", orderId);
            }
        }
    }
    
    private OrderResponse mapToResponse(Order order) {
        return new OrderResponse(
                order.getOrderId(),
                order.getUserId(),
                order.getItemId(),
                order.getQuantity(),
                order.getUnitPrice(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt()
        );
    }
}