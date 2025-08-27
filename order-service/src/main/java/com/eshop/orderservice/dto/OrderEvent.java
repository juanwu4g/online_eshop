package com.eshop.orderservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderEvent {
    
    private String eventType; // ORDER_PAID, ORDER_CANCELLED
    private Integer version = 1;
    private Instant timestamp;
    private OrderEventData data;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderEventData {
        private UUID orderId;
        private UUID userId;
        private String itemId;
        private Integer quantity;
    }
}