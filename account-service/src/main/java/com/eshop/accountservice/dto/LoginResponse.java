package com.eshop.accountservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {
    
    private String accessToken;
    private String tokenType;
    private long expiresIn; // in seconds
    
    public LoginResponse(String accessToken, long expiresInHours) {
        this.accessToken = accessToken;
        this.tokenType = "Bearer";
        this.expiresIn = expiresInHours * 3600; // convert hours to seconds
    }
}