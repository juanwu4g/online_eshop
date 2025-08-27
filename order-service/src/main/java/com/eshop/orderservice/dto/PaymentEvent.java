package com.eshop.orderservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentEvent {
    
    private String eventType; // PAYMENT_COMPLETED, PAYMENT_FAILED, PAYMENT_REFUNDED
    private Integer version = 1;
    private Instant timestamp;
    private PaymentEventData data;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentEventData {
        private UUID orderId;
        private UUID paymentId;
        private BigDecimal amount;
    }
}