package com.eshop.orderservice.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("orders_by_id")
public class Order {
    
    @PrimaryKey
    private UUID orderId;
    
    @Column("user_id")
    private UUID userId;
    
    @Column("item_id")
    private String itemId;
    
    @Column("qty")
    private Integer quantity;
    
    @Column("unit_price")
    private BigDecimal unitPrice;
    
    @Column("status")
    private String status; // CREATED, PAID, CANCELLED, PAYMENT_FAILED
    
    @Column("created_at")
    private Instant createdAt;
    
    // Helper method
    public BigDecimal getTotalAmount() {
        if (quantity != null && unitPrice != null) {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
        return BigDecimal.ZERO;
    }
}