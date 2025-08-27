package com.eshop.accountservice.entity;

import com.eshop.accountservice.dto.AddressDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    
    @Column(name = "full_name", nullable = false)
    private String fullName;
    
    @Column(name = "shipping_address", columnDefinition = "TEXT")
    private String shippingAddressJson;
    
    @Column(name = "billing_address", columnDefinition = "TEXT") 
    private String billingAddressJson;
    
    @CreationTimestamp
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    // Transient fields for address objects
    @Transient
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    // Helper methods to convert between AddressDto and JSON
    public void setShippingAddress(AddressDto address) {
        this.shippingAddressJson = address != null ? toJson(address) : null;
    }
    
    public AddressDto getShippingAddress() {
        return fromJson(this.shippingAddressJson, AddressDto.class);
    }
    
    public void setBillingAddress(AddressDto address) {
        this.billingAddressJson = address != null ? toJson(address) : null;
    }
    
    public AddressDto getBillingAddress() {
        return fromJson(this.billingAddressJson, AddressDto.class);
    }
    
    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error converting to JSON", e);
        }
    }
    
    private <T> T fromJson(String json, Class<T> clazz) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error converting from JSON", e);
        }
    }
}