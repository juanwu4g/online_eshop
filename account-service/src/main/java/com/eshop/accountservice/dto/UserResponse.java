package com.eshop.accountservice.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class UserResponse {
    
    private UUID id;
    private String email;
    private String fullName;
    private AddressDto shippingAddress;
    private AddressDto billingAddress;
    private LocalDateTime createdAt;
}