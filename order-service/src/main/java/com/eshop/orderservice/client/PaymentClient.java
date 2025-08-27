package com.eshop.orderservice.client;

import com.eshop.orderservice.dto.PaymentRequest;
import com.eshop.orderservice.dto.PaymentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "payment-service", url = "${clients.payment.base-url}")
public interface PaymentClient {
    
    @PostMapping("/api/v1/payments")
    ResponseEntity<PaymentResponse> submitPayment(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody PaymentRequest request
    );
}