package com.eshop.accountservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.UUID;

@Data
@AllArgsConstructor
public class RegisterResponse {
    
    private UUID userId;
    private String message;
    
    public RegisterResponse(UUID userId) {
        this.userId = userId;
        this.message = "User registered successfully";
    }
}