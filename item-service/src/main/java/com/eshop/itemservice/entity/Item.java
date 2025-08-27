package com.eshop.itemservice.entity;

import com.eshop.itemservice.dto.CategoryDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "items")
public class Item {
    
    @Id
    private String id;
    
    @Indexed
    private String name;
    
    private String description;
    
    @Indexed
    private BigDecimal price;
    
    private CategoryDto category;
    
    @Indexed
    private Integer stockQuantity;
    
    @Indexed(unique = true, sparse = true)
    private String sku;
    
    @Indexed
    private String brand;
    
    @Indexed
    private Boolean active = true;
    
    // Flexible specifications stored as nested document
    // This allows for different product types with varying attributes
    private Map<String, Object> specifications;
    
    private String[] imageUrls;
    
    private BigDecimal weight;
    private String weightUnit = "kg";
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
    
    // Helper methods
    public Boolean isInStock() {
        return stockQuantity != null && stockQuantity > 0;
    }
    
    public String getAvailabilityStatus() {
        if (stockQuantity == null || stockQuantity <= 0) {
            return "OUT_OF_STOCK";
        } else if (stockQuantity <= 5) {
            return "LOW_STOCK";
        } else {
            return "IN_STOCK";
        }
    }
    
    public void decrementStock(Integer quantity) {
        if (stockQuantity != null && stockQuantity >= quantity) {
            stockQuantity -= quantity;
        }
    }
    
    public void incrementStock(Integer quantity) {
        if (stockQuantity != null && quantity > 0) {
            stockQuantity += quantity;
        } else if (stockQuantity == null) {
            stockQuantity = quantity;
        }
    }
}