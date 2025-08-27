package com.eshop.itemservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemRequest {
    
    @NotBlank(message = "Item name is required")
    @Size(min = 2, max = 100, message = "Item name must be between 2 and 100 characters")
    private String name;
    
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;
    
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "Price format is invalid")
    private BigDecimal price;
    
    @Valid
    @NotNull(message = "Category is required")
    private CategoryDto category;
    
    @NotNull(message = "Stock quantity is required")
    @Min(value = 0, message = "Stock quantity cannot be negative")
    private Integer stockQuantity;
    
    private String sku;
    
    @Size(max = 100, message = "Brand name cannot exceed 100 characters")
    private String brand;
    
    private Boolean active = true;
    
    // Flexible specifications stored as key-value pairs
    // Examples: {"color": "red", "size": "large", "material": "cotton"}
    private Map<String, Object> specifications;
    
    // Image URLs
    private String[] imageUrls;
    
    @DecimalMin(value = "0.0", message = "Weight cannot be negative")
    private BigDecimal weight;
    
    @Size(max = 50, message = "Weight unit cannot exceed 50 characters")
    private String weightUnit = "kg";
}