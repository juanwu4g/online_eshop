package com.eshop.orderservice.listener;

import com.eshop.orderservice.dto.PaymentEvent;
import com.eshop.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventListener {
    
    private final OrderService orderService;
    
    @KafkaListener(topics = "payments.events", groupId = "order-service-group", 
                   containerFactory = "paymentEventKafkaListenerContainerFactory")
    public void handlePaymentEvent(PaymentEvent event) {
        log.info("Received payment event: {} for order: {}", 
                event.getEventType(), event.getData().getOrderId());
        
        try {
            orderService.handlePaymentEvent(event);
        } catch (Exception e) {
            log.error("Failed to process payment event: {}", e.getMessage(), e);
        }
    }
}