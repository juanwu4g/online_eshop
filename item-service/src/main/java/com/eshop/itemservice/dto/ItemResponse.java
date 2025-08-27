package com.eshop.itemservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemResponse {
    
    private String id;
    private String name;
    private String description;
    private BigDecimal price;
    private CategoryDto category;
    private Integer stockQuantity;
    private String sku;
    private String brand;
    private Boolean active;
    private Map<String, Object> specifications;
    private String[] imageUrls;
    private BigDecimal weight;
    private String weightUnit;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Computed fields
    private Boolean inStock;
    private String availability;
    
    public Boolean getInStock() {
        return stockQuantity != null && stockQuantity > 0;
    }
    
    public String getAvailability() {
        if (stockQuantity == null || stockQuantity <= 0) {
            return "OUT_OF_STOCK";
        } else if (stockQuantity <= 5) {
            return "LOW_STOCK";
        } else {
            return "IN_STOCK";
        }
    }
}